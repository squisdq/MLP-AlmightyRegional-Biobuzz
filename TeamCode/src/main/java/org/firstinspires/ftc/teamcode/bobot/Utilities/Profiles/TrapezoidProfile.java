package org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles;

public class TrapezoidProfile extends MotionProfile {
    public double maxVel, maxAcc;

    public TrapezoidProfile(double maxVel, double maxAcc) {
        this.maxVel = maxVel;
        this.maxAcc = maxAcc;
    }

    @Override
    public double update(double target, double dt) {
        double error = target - pos;
        double goal = Math.signum(error) * Math.min(maxVel, Math.sqrt(2 * maxAcc * Math.abs(error)));
        vel += Math.max(-maxAcc * dt, Math.min(maxAcc * dt, goal - vel));
        pos += vel * dt;
        if ((target - pos) * error <= 0) {
            pos = target;
            vel = 0;
        }
        return pos;
    }
}
