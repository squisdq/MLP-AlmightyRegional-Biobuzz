package org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware;

import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class CachingDistanceSensor {
    private final DistanceSensor sensor;
    private double distance;
    private long lastTime;
    private long interval = 50000000L;

    public CachingDistanceSensor(HardwareMap map, String id) {
        sensor = map.get(DistanceSensor.class, id);
    }

    public double getDistance() {
        if (System.nanoTime() - lastTime > interval) {
            distance = sensor.getDistance(DistanceUnit.CM);
            lastTime = System.nanoTime();
        }
        return distance;
    }

    public void setInterval(long millis) {
        interval = millis * 1000000L;
    }
}