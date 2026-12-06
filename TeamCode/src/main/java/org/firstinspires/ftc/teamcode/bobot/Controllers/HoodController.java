package org.firstinspires.ftc.teamcode.bobot.Controllers;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.MLPLut;

@Config
public class HoodController {
    private final CachingServo hServo;
    private final MLPLut hLut;

    public static double minPos = 0, maxPos = 1;

    private double pos;

    public HoodController(HardwareMap hMap){
        hServo = new CachingServo(hMap, "hServo");
        hServo.setDirection(Servo.Direction.REVERSE);

        hLut = MLPLut.builder()
                .add(36, 0.75)
                .add(43, 0.75)
                .add(50, 0.75)
                .add(60, 0.75)
                .add(70, 0.75)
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