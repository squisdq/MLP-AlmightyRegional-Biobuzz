package org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware;

import android.graphics.Color;

import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class CachingRawColorSensor {
    private final ColorSensor sensor;
    private int argb;
    private long lastTime;
    private long interval = 50000000L;

    public CachingRawColorSensor(HardwareMap map, String id) {
        sensor = map.get(ColorSensor.class, id);
    }

    public int getArgb() {
        if (System.nanoTime() - lastTime > interval) {
            argb = sensor.argb();
            lastTime = System.nanoTime();
        }
        return argb;
    }

    public void setInterval(long millis) {
        interval = millis * 1000000L;
    }
}