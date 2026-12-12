package org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;

public class CachingNormalizedColorSensor {
    private final NormalizedColorSensor sensor;
    private NormalizedRGBA colors = new NormalizedRGBA();
    private long lastTime;
    private long interval = 50000000L;

    public CachingNormalizedColorSensor(HardwareMap map, String id) {
        sensor = map.get(NormalizedColorSensor.class, id);
    }

    public NormalizedRGBA getColors() {
        if (System.nanoTime() - lastTime > interval) {
            colors = sensor.getNormalizedColors();
            lastTime = System.nanoTime();
        }
        return colors;
    }

    public void setInterval(long millis) {
        interval = millis * 1000000L;
    }
}