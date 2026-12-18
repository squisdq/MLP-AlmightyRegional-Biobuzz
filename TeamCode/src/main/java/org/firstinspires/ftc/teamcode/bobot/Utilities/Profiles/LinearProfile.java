package org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles;

public class LinearProfile extends MotionProfile {
    public double maxVel;

    public LinearProfile(double maxVel) {
        this.maxVel = maxVel;
    }

    @Override
    public double update(double target, double dt) {
        vel = Math.max(-maxVel, Math.min(maxVel, (target - pos) / dt));
        pos += vel * dt;
        return pos;
    }
}
