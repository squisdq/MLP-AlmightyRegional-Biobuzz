package org.firstinspires.ftc.teamcode.bobot.Utilities.PowerControllers;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.LowPassFilter;

public class EnhancedPowerController {
    public enum State { spinUp, hold, coast }

    private final PSVController psv = new PSVController(0, 0, 0);
    private final LowPassFilter filter = new LowPassFilter(1);
    private double threshold, coastThreshold, kHysteresis;
    private boolean coastEnabled = true;
    private State state = State.spinUp;

    public EnhancedPowerController(double kP, double kS, double kV, double threshold,
                                   double coastThreshold, double kHyst, double alpha) {
        set(kP, kS, kV, threshold, coastThreshold, kHyst, alpha);
    }

    public void set(double kP, double kS, double kV, double threshold,
                    double coastThreshold, double kHyst, double alpha) {
        psv.setPSV(kP, kS, kV);
        filter.setAlpha(alpha);
        this.threshold = threshold;
        this.coastThreshold = coastThreshold;
        this.kHysteresis = kHyst;
    }

    public void setCoastEnabled(boolean enabled) {
        this.coastEnabled = enabled;
    }

    public State getState() {
        return state;
    }

    public double calculate(double current, double target, double voltage) {
        double velocity = filter.calculate(current);
        double error = target - velocity;

        if (target == 0) {
            state = State.coast;
            return 0.0;
        }

        // Once in a state, the exit point is scaled by kHysteresis, so the state holds steady near the edge
        double spinUpEdge = state == State.spinUp ? threshold * kHysteresis : threshold;
        double coastEdge  = state == State.coast  ? coastThreshold * kHysteresis : coastThreshold;

        if (error > spinUpEdge)
            state = State.spinUp;
        else if (coastEnabled && -error > coastEdge)
            state = State.coast;
        else
            state = State.hold;

        switch (state) {
            case spinUp: return 1.0;
            case coast:  return 0.0;
            default:     return Math.max(-1.0, Math.min(1.0, psv.calculate(velocity, target, voltage)));
        }
    }
}