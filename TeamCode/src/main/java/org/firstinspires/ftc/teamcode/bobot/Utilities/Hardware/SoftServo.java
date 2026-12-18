package org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles.MotionProfile;

public class SoftServo {
    private final CachingServo[] servos;
    private final ElapsedTime timer = new ElapsedTime();
    public final MotionProfile profile;
    private double target;

    public SoftServo(HardwareMap map, MotionProfile profile, double start, String... ids) {
        this.profile = profile;
        servos = new CachingServo[ids.length];
        for (int i = 0; i < ids.length; i++)
            servos[i] = new CachingServo(map, ids[i]);
        target = start;
        profile.reset(start);
    }

    public void setTarget(double target) {
        this.target = target;
    }

    public void write() {
        double pos = profile.update(target, Math.min(timer.seconds(), 0.05));
        timer.reset();
        for (CachingServo servo : servos)
            servo.set(pos);
    }

    public boolean atTarget(double tolerance) {
        return profile.atTarget(target, tolerance);
    }

    public double getPosition() {
        return profile.pos();
    }

    public double getTarget() {
        return target;
    }

    public CachingServo[] get() {
        return servos;
    }
}
