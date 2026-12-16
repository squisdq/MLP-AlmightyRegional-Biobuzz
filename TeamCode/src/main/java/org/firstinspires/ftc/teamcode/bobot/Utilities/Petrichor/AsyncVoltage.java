package org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor;

import com.qualcomm.robotcore.hardware.VoltageSensor;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class AsyncVoltage implements InvocationHandler {
    private final VoltageSensor sensor;
    private volatile double voltage;

    private AsyncVoltage(VoltageSensor sensor){
        this.sensor = sensor;
        voltage = sensor.getVoltage();
        PetrichorCore.add(this);
    }

    public static VoltageSensor wrap(VoltageSensor sensor){
        return (VoltageSensor) Proxy.newProxyInstance(
                VoltageSensor.class.getClassLoader(),
                new Class<?>[]{VoltageSensor.class},
                new AsyncVoltage(sensor));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        switch(method.getName()){
            case "getVoltage":
                return voltage;
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
        }
        try {
            return method.invoke(sensor, args);
        } catch(InvocationTargetException e){
            throw e.getCause();
        }
    }

    void poll(){
        voltage = sensor.getVoltage();
    }
}
