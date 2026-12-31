package org.firstinspires.ftc.teamcode.bobot;

import static org.junit.Assume.assumeTrue;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector2D;

import org.junit.Test;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TurretMath;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.ShotTable;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MatchReplay {
    @Test
    public void replay() throws IOException {
        File[] logs = new File("datalog").listFiles((dir, name) -> name.endsWith(".csv"));
        assumeTrue("Положи CSV из /sdcard/FIRST/datalog в TeamCode/datalog", logs != null && logs.length > 0);
        File out = new File("build/replay");
        out.mkdirs();
        for (File log : logs)
            replay(log, new File(out, log.getName()));
    }

    private void replay(File log, File result) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(log));
             PrintWriter writer = new PrintWriter(new FileWriter(result))) {
            List<String> names = Arrays.asList(reader.readLine().split(","));
            if (!names.contains("hiveX")) {
                System.out.println(log.getName() + ": нет колонок прицеливания, пропускаю");
                return;
            }
            writer.println("t,x,y,angleLog,angleNew,distLog,distNew,flywheelLog,flywheelNew,hoodLog,hoodNew");
            double maxAngle = 0, maxFlywheel = 0, hold = 0;
            boolean hasHold = false;
            int rows = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                String[] cells = line.split(",", -1);
                double[] v = new double[names.size()];
                for (int i = 0; i < v.length; i++)
                    v[i] = i < cells.length && !cells[i].isEmpty() ? Double.parseDouble(cells[i]) : Double.NaN;
                double mode = v[names.indexOf("mode")];
                if (Double.isNaN(mode) || mode != 0)
                    continue;

                Pose pose = new Pose(v[names.indexOf("x")], v[names.indexOf("y")], v[names.indexOf("heading")]);
                Pose hive = new Pose(v[names.indexOf("hiveX")], v[names.indexOf("hiveY")]);
                Vector2D vel = Vector2D.cartesian(v[names.indexOf("vx")], v[names.indexOf("vy")]);
                double omega = v[names.indexOf("omega")];
                boolean swm = v[names.indexOf("swm")] == 1, lut = v[names.indexOf("lut")] == 1;

                double angle = swm ? TurretMath.calculateGoalCentricAngle(pose, vel, omega, hive) : TurretMath.calculateEndAngle(pose, hive);
                double distance = TurretMath.getEndDistance(pose, hive);
                Pose shot = swm ? TurretMath.getFuturePose(pose, vel, omega, hive) : TurretMath.shooterPose(pose);
                double dx = Math.abs(hive.x() - shot.x()), dy = Math.abs(hive.y() - shot.y());
                double lutDistance = Math.hypot(dx, dy);
                if (distance >= MLPConstants.nearRadius || !hasHold) {
                    hold = angle;
                    hasHold = true;
                }
                double flywheelLog = v[names.indexOf("flywheel")], hoodLog = v[names.indexOf("hood")];
                double flywheel = lut ? ShotTable.flywheel.get(dx, dy) : flywheelLog;
                double hood = lut ? ShotTable.hood.get(dx, dy) : hoodLog;
                double angleLog = v[names.indexOf("angle")];

                maxAngle = Math.max(maxAngle, Math.abs(angleLog - hold));
                maxFlywheel = Math.max(maxFlywheel, Math.abs(flywheelLog - flywheel));
                rows++;
                writer.printf(Locale.US, "%s,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%.0f,%.0f,%.3f,%.3f%n", cells[0], pose.x(), pose.y(),
                        angleLog, hold, v[names.indexOf("lutDistance")], lutDistance, flywheelLog, flywheel, hoodLog, hood);
            }
            System.out.printf(Locale.US, "%s: %d строк, max Δугол %.2f°, max Δобороты %.0f -> %s%n", log.getName(), rows, maxAngle, maxFlywheel, result.getPath());
        }
    }
}
