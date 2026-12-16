package org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor;

import com.qualcomm.robotcore.hardware.ServoControllerEx;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.configuration.typecontainers.ServoConfigurationType;

public class AsyncServo extends ServoImplEx {
    private volatile double target = -1;
    private double sent = -1;

    AsyncServo(ServoImplEx servo){
        super((ServoControllerEx) servo.getController(), servo.getPortNumber(), ServoConfigurationType.getStandardServoType());
        PetrichorCore.add(this);
    }

    @Override
    public void setPosition(double position){
        target = position;
    }

    @Override
    public double getPosition(){
        return target < 0 ? super.getPosition() : target;
    }

    @Override
    public void setPwmEnable(){
        super.setPwmEnable();
        sent = -1;
    }

    void flush(){
        double position = target;
        if(position >= 0 && position != sent){
            sent = position;
            super.setPosition(position);
        }
    }
}
