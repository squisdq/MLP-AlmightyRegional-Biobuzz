package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.SoftServo;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles.TrapezoidProfile;

@Config
public class Turret implements Subsystem {
    public static double range = 399.375, zero = 0, limit = 180, tolerance = 2, maxVel = 400, maxAcc = 2500;

    private final SoftServo servo;
    private final TrapezoidProfile profile = new TrapezoidProfile(maxVel / range, maxAcc / range);
    private double angle;

    public Turret(HardwareMap hMap) {
        servo = new SoftServo(hMap, profile, toPos(0), "tServo1", "tServo2");
        for (CachingServo s : servo.get()) {
            s.setPwm(500, 2500);
            s.setThreshold(0.0003);
        }
    }

    private static double toPos(double angle) {
        return 0.5 - (angle + zero) / range;
    }

    public void setAngle(double target) {
        double near = angle + AngleUnit.normalizeDegrees(target - angle), wrapped = AngleUnit.normalizeDegrees(target);
        angle = Math.abs(near) <= limit ? near : Math.abs(wrapped) <= limit ? wrapped : Math.copySign(limit, near);
    }

    public boolean ready() {
        return servo.atTarget(tolerance / range);
    }

    @Override
    public void write() {
        profile.maxVel = maxVel / range;
        profile.maxAcc = maxAcc / range;
        servo.setTarget(toPos(angle));
        servo.write();
    }

    @Override
    public void debug(Telemetry telemetry) {
        telemetry.addLine("----- TURRET CONTROLLER -----");
        telemetry.addData("TC: Angle", angle);
        telemetry.addData("TC: Target Pos", servo.getTarget());
        telemetry.addData("TC: Current Pos", servo.getPosition());
        telemetry.addData("TC: Ready", ready());
    }
}
