package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

public class DropDownController {
    private final CachingServo dropServo;

    private final double upPos = 0.5;
    private final double downPos = 0.1;
    private double pos = upPos;

    public DropDownController(HardwareMap hMap){
        dropServo = new CachingServo(hMap, "dropServo");
        dropServo.setDirection(Servo.Direction.FORWARD);
        dropServo.setPwm(500, 2500);
    }

    public void setUpPos(){
        pos = upPos;
    }

    public void setDownPos(){
        pos = downPos;
    }

    public void setPos(double pos){
        this.pos = pos;
    }

    public void update(){
        dropServo.set(pos);
    }
}