package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingMotor;

public class IntakeController implements Subsystem {
    private final CachingMotor iMotor1, iMotor2;

    private double iPower;

    public IntakeController(HardwareMap hMap){
        iMotor1 = new CachingMotor(hMap, "iMotor1");
        iMotor2 = new CachingMotor(hMap, "iMotor2");
        iMotor1.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    public void intake(double power){
        iPower = power;
    }

    public double getPower(){
        return iPower;
    }

    @Override
    public void update(){
        iMotor1.set(iPower);
        iMotor2.set(iPower);
    }

    @Override
    public void debug(Telemetry telemetry){
        telemetry.addLine("----- INTAKE CONTROLLER -----");
        telemetry.addData("IC: power: ", iPower);
    }
}
