package org.firstinspires.ftc.teamcode.bobot.Utilities.Control;

public class EnhancedPowerController {
    public enum State { spinUp, hold, spinDown }

    private final PSVController psv = new PSVController(0, 0, 0);
    private final LowPassFilter filter = new LowPassFilter(1);
    private double kS, kV, threshold, kSpinDown, kHysteresis;
    private State state = State.spinUp;

    public EnhancedPowerController(double kP, double kS, double kV, double threshold, double kSpinDown, double kHysteresis, double alpha) {
        set(kP, kS, kV, threshold, kSpinDown, kHysteresis, alpha);
    }

    public void set(double kP, double kS, double kV, double threshold, double kSpinDown, double kHysteresis, double alpha) {
        psv.setPSV(kP, kS, kV);
        filter.setAlpha(alpha);
        this.kS = kS;
        this.kV = kV;
        this.threshold = threshold;
        this.kSpinDown = kSpinDown;
        this.kHysteresis = kHysteresis;
    }

    public State getState() {
        return state;
    }

    public double calculate(double current, double target, double voltage) {
        double velocity = filter.calculate(current);
        if (target <= 0) {
            state = State.spinDown;
            return 0;
        }
        double error = target - velocity;
        if (error > (state == State.spinUp ? threshold * kHysteresis : threshold))
            state = State.spinUp;
        else
            state = spinDown(velocity, target) ? State.spinDown : State.hold;

        switch (state) {
            case spinUp:   return 1;
            case spinDown: return 0;
            default:       return clip(psv.calculate(velocity, target, voltage));
        }
    }

    public double calculateIdle(double current, double target, double voltage) {
        double velocity = filter.calculate(current);
        state = target <= 0 || spinDown(velocity, target) ? State.spinDown : State.hold;
        return state == State.spinDown ? 0 : clip((kS + kV * target) * 12 / voltage);
    }

    private boolean spinDown(double velocity, double target) {
        return velocity > target * (1 + (state == State.spinDown ? kSpinDown * kHysteresis : kSpinDown));
    }

    private static double clip(double power) {
        return Math.max(0, Math.min(1, power));
    }
}
