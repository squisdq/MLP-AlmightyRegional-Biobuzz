package org.firstinspires.ftc.teamcode.bobot.Utilities.Log;

import android.content.Context;

import com.qualcomm.ftccommon.FtcEventLoop;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpModeManagerNotifier;

import org.firstinspires.ftc.ftccommon.external.OnCreateEventLoop;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DataLog implements OpModeManagerNotifier.Notifications {
    private static final DataLog instance = new DataLog();
    private static final Map<String, Integer> columns = new LinkedHashMap<>();
    private static final List<double[]> rows = new ArrayList<>();
    private static double[] current = new double[64];
    private static long start;

    static {
        reset();
    }

    @OnCreateEventLoop
    public static void attach(Context context, FtcEventLoop eventLoop) {
        eventLoop.getOpModeManager().registerListener(instance);
    }

    public static File folder() {
        return new File(AppUtil.FIRST_FOLDER, "datalog");
    }

    public static void put(String name, double value) {
        Integer index = columns.get(name);
        if (index == null) {
            index = columns.size();
            columns.put(name, index);
            if (index >= current.length) {
                int length = current.length;
                current = Arrays.copyOf(current, length * 2);
                Arrays.fill(current, length, current.length, Double.NaN);
            }
        }
        current[index] = value;
    }

    public static void put(String name, boolean value) {
        put(name, value ? 1 : 0);
    }

    public static void next() {
        if (rows.size() >= 200000)
            return;
        current[0] = (System.nanoTime() - start) / 1e9;
        rows.add(Arrays.copyOf(current, columns.size()));
        Arrays.fill(current, Double.NaN);
    }

    private static void reset() {
        rows.clear();
        columns.clear();
        columns.put("t", 0);
        Arrays.fill(current, Double.NaN);
        start = System.nanoTime();
    }

    @Override
    public void onOpModePreInit(OpMode opMode) {
        reset();
    }

    @Override
    public void onOpModePreStart(OpMode opMode) {}

    @Override
    public void onOpModePostStop(OpMode opMode) {
        if (rows.isEmpty())
            return;

        List<double[]> data = new ArrayList<>(rows);
        List<String> names = new ArrayList<>(columns.keySet());
        String file = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date())
                + "_" + opMode.getClass().getSimpleName() + ".csv";
        reset();
        new Thread(() -> write(file, names, data)).start();
    }

    private static void write(String file, List<String> names, List<double[]> data) {
        File folder = folder();
        folder.mkdirs();
        File temp = new File(folder, file + ".tmp");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(temp))) {
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < names.size(); i++)
                line.append(i > 0 ? "," : "").append(names.get(i));
            writer.write(line.append('\n').toString());

            for (double[] row : data) {
                line.setLength(0);
                for (int i = 0; i < names.size(); i++) {
                    if (i > 0)
                        line.append(',');
                    if (i < row.length && !Double.isNaN(row[i]))
                        line.append(row[i]);
                }
                writer.write(line.append('\n').toString());
            }
        } catch (IOException e) {
            temp.delete();
            return;
        }
        temp.renameTo(new File(folder, file));
    }
}
