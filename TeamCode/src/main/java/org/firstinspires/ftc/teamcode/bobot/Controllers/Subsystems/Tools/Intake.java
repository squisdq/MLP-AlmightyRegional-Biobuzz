package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingMotor;

public class Intake implements Subsystem {
    private final CachingMotor iMotor1, iMotor2;
    private double power;

    public Intake(HardwareMap hMap) {
        iMotor1 = new CachingMotor(hMap, "iMotor1");
        iMotor2 = new CachingMotor(hMap, "iMotor2");
        iMotor1.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void setPower(double power) {
        this.power = power;
    }

    public double getPower() {
        return power;
    }

    @Override
    public void write() {
        iMotor1.set(power);
        iMotor2.set(power);
    }

    @Override
    public void debug(Telemetry telemetry) {
        telemetry.addData("Intake", power);
    }
}
