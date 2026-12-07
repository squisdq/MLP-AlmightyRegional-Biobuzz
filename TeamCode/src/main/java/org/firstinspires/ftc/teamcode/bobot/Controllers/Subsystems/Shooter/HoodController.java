package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.MLPLut;

@Config
public class HoodController {
    private final CachingServo hServo;
    private final MLPLut hLut;

    public static double minPos = 0.3, maxPos = 0.6;

    private double pos;

    public HoodController(HardwareMap hMap){
        hServo = new CachingServo(hMap, "hServo");

        hLut = MLPLut.builder()
                .add(27, 0.4)
                .add(33, 0.36)
                .add(50, 0.3)
                .add(62, 0.3)
                .add(69, 0.3)
                .allowExtrapolation(true)
                .build();
    }

    public void setPos(double pos){
        this.pos = Range.clip(pos, minPos, maxPos);
        hServo.set(this.pos);
    }

    public void setDistance(double distance){
        setPos(hLut.get(distance));
    }

    public void debug(MultipleTelemetry telemetry){
        telemetry.addData("HC: Pos", pos);
    }
}    