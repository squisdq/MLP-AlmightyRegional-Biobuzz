package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

@Config
public class PushBackController implements Subsystem {
    public static double upPos = 0.62, flowerPos = 0.12;

    private final CachingServo armServo;
    private double pos = upPos;

    public PushBackController(HardwareMap hMap){
        armServo = new CachingServo(hMap, "armServo");
        armServo.setDirection(Servo.Direction.FORWARD);
        armServo.setPwm(500, 2500);
    }

    public void setUpPos(){
        pos = upPos;
    }

    public void setFlowerPos(){
        pos = flowerPos;
    }

    public void setPos(double pos){
        this.pos = pos;
    }

    @Override
    public void update(){
        armServo.set(pos);
    }
}
