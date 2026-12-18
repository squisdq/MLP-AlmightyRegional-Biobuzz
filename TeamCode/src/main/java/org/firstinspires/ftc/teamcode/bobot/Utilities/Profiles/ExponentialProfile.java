package org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles;

public class ExponentialProfile extends MotionProfile {
    public double tau;

    public ExponentialProfile(double tau) {
        this.tau = tau;
    }

    @Override
    public double update(double target, double dt) {
        double step = (target - pos) * (1 - Math.exp(-dt / tau));
        vel = step / dt;
        pos += step;
        return pos;
    }
}
