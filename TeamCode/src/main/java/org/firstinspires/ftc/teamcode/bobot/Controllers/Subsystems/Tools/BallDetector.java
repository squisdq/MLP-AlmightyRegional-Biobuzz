package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingDistanceSensor;

@Config
public class BallDetector implements Subsystem {
    public static double fullDistance = 1.2, fullMs = 200, intervalMs = 30;

    private final CachingDistanceSensor[] sensors;
    private final double[] distances = {99, 99};
    private final ElapsedTime timer = new ElapsedTime(), readTimer = new ElapsedTime();
    private int next;
    private boolean full;

    public BallDetector(HardwareMap hMap) {
        sensors = new CachingDistanceSensor[]{
                new CachingDistanceSensor(hMap, "bigBallsDetector1"),
                new CachingDistanceSensor(hMap, "bigBallsDetector2")
        };
    }

    @Override
    public void read() {
        if (readTimer.milliseconds() > intervalMs) {
            readTimer.reset();
            distances[next] = sensors[next].getDistance();
            next = 1 - next;
        }
        if (Math.min(distances[0], distances[1]) > fullDistance)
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
        telemetry.addData("BallDetector", "%.1f / %.1f cm  full %b", distances[0], distances[1], full);
    }
}
