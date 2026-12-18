package org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles;

public class SCurveProfile extends MotionProfile {
    public static double kBrake = 0.9, kLag = 0.5;
    public double maxVel, maxAcc, maxJerk;

    public SCurveProfile(double maxVel, double maxAcc, double maxJerk) {
        this.maxVel = maxVel;
        this.maxAcc = maxAcc;
        this.maxJerk = maxJerk;
    }

    @Override
    public double update(double target, double dt) {
        double error = target - pos;
        double ahead = error - vel * maxAcc / maxJerk * kLag;
        double goal = Math.signum(ahead) * Math.min(maxVel, Math.sqrt(2 * maxAcc * kBrake * Math.abs(ahead)));
        double goalAcc = Math.max(-maxAcc, Math.min(maxAcc, (goal - vel) * maxJerk / maxAcc));
        acc += Math.max(-maxJerk * dt, Math.min(maxJerk * dt, goalAcc - acc));
        vel += acc * dt;
        pos += vel * dt;
        if ((target - pos) * error <= 0 && Math.abs(vel) < maxAcc * dt * 5) {
            pos = target;
            vel = 0;
            acc = 0;
        }
        return pos;
    }
}
