package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

@Config
public class HoodController implements Subsystem {
    public static double minPos = 0.3, maxPos = 0.6;

    private final CachingServo hServo;
    private double pos = minPos;

    public HoodController(HardwareMap hMap){
        hServo = new CachingServo(hMap, "hServo");
    }

    public void setPos(double pos){
        this.pos = Range.clip(pos, minPos, maxPos);
    }

    @Override
    public void update(){
        hServo.set(pos);
    }

    @Override
    public void debug(Telemetry telemetry){
        telemetry.addData("HC: Pos", pos);
    }
}
