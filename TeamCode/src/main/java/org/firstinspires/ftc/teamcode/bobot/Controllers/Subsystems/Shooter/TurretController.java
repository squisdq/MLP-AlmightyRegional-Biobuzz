package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

@Config
public class TurretController implements Subsystem {
    private final CachingServo tServo1, tServo2;
    private final ElapsedTime blockTimer = new ElapsedTime();

    public static double jumpAngle = 120, settleMs = 500;

    private double tAngle = 0, tPos = 0.5;

    public TurretController(HardwareMap hMap){
        tServo1 = new CachingServo(hMap, "tServo1");
        tServo1.setPwm(500, 2500);
        tServo1.setThreshold(0.0003);
        tServo2 = new CachingServo(hMap, "tServo2");
        tServo2.setPwm(500, 2500);
        tServo2.setThreshold(0.0003);
    }

    public void setAngle(double tAngle){
        this.tAngle = Range.clip(AngleUnit.normalizeDegrees(tAngle), -160, 160);
    }

    public boolean ready(){
        return blockTimer.milliseconds() > settleMs;
    }

    @Override
    public void update(){
        double pos = (175 - tAngle) / 350.0;

        if(Math.abs(pos - tPos) * 350 > jumpAngle)
            blockTimer.reset();

        tPos = pos;

        tServo1.set(tPos);
        tServo2.set(tPos);
    }

    @Override
    public void debug(Telemetry telemetry){
        telemetry.addLine("----- TURRET CONTROLLER -----");
        telemetry.addData("tPos", tPos);
        telemetry.addData("tAngle", tAngle);
        telemetry.addData("ready", ready());
    }
}