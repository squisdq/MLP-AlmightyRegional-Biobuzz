package org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor;

import com.qualcomm.robotcore.hardware.DcMotorEx;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class AsyncMotor implements InvocationHandler {
    private final DcMotorEx motor;
    private volatile double target;
    private double last;

    private AsyncMotor(DcMotorEx motor){
        this.motor = motor;
        PetrichorCore.add(this);
    }

    public static DcMotorEx wrap(DcMotorEx motor){
        return (DcMotorEx) Proxy.newProxyInstance(
                DcMotorEx.class.getClassLoader(),
                new Class<?>[]{DcMotorEx.class},
                new AsyncMotor(motor));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        switch(method.getName()){
            case "setPower":
                target = (double) args[0];
                return null;
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
        }
        try {
            return method.invoke(motor, args);
        } catch(InvocationTargetException e){
            throw e.getCause();
        }
    }

    void flush(){
        double power = target;
        if(power != last){
            last = power;
            motor.setPower(power);
        }
    }

    void stop(){
        motor.setPower(0);
    }
}