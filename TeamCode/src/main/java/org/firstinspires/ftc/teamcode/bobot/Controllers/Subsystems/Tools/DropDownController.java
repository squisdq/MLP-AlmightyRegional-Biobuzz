package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

@Config
public class DropDownController implements Subsystem {
    public static double upPos = 0.5, downPos = 0.1;

    private final CachingServo dropServo;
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

    @Override
    public void update(){
        dropServo.set(pos);
    }
}
