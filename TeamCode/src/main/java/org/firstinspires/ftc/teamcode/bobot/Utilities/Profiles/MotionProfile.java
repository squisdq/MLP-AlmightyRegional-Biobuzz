package org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles;

public abstract class MotionProfile {
    protected double pos, vel, acc;

    public void reset(double pos) {
        this.pos = pos;
        vel = 0;
        acc = 0;
    }

    public abstract double update(double target, double dt);

    public double at(double start, double end, double t) {
        double p = pos, v = vel, a = acc;
        reset(start);
        for (double time = 0; time < t; time += 0.005)
            update(end, Math.min(0.005, t - time));
        double result = pos;
        pos = p;
        vel = v;
        acc = a;
        return result;
    }

    public boolean atTarget(double target, double tolerance) {
        return Math.abs(target - pos) < tolerance;
    }

    public double pos() {
        return pos;
    }

    public double vel() {
        return vel;
    }
}
