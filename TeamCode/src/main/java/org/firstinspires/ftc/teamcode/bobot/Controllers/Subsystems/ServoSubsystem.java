package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

public abstract class ServoSubsystem implements Subsystem {
    protected final CachingServo servo;
    protected double pos;

    public ServoSubsystem(HardwareMap hMap, String id, double pos, double minPwm, double maxPwm) {
        servo = new CachingServo(hMap, id);
        servo.setPwm(minPwm, maxPwm);
        this.pos = pos;
    }

    public void setPos(double pos) {
        this.pos = pos;
    }

    public double getPos() {
        return pos;
    }

    @Override
    public void write() {
        servo.set(pos);
    }

    @Override
    public void debug(Telemetry telemetry) {
        telemetry.addData(getClass().getSimpleName(), pos);
    }
}
