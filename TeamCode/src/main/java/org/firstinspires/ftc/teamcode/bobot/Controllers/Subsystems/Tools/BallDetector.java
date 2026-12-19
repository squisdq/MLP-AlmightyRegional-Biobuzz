package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingDistanceSensor;

@Config
public class BallDetector implements Subsystem {
    public static double fullDistance = 3, fullMs = 150;
    public static long intervalMs = 30;

    private final CachingDistanceSensor sensor;
    private final ElapsedTime timer = new ElapsedTime();
    private double distance;
    private boolean full;

    public BallDetector(HardwareMap hMap) {
        sensor = new CachingDistanceSensor(hMap, "bigBallsDetector");
    }

    @Override
    public void read() {
        sensor.setInterval(intervalMs);
        distance = sensor.getDistance();
        if (distance > fullDistance)
            timer.reset();
        full = timer.milliseconds() > fullMs;
    }

    @Override
    public void write() {}

    public boolean isFull() {
        return full;
    }

    @Override
    public void debug(Telemetry telemetry) {
        telemetry.addData("BallDetector", "%.1f cm  full %b", distance, full);
    }
}
