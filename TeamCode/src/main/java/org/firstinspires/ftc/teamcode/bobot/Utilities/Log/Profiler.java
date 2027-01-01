package org.firstinspires.ftc.teamcode.bobot.Utilities.Log;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public class Profiler {
    private static final int size = 256;
    private static final Map<String, double[]> sections = new LinkedHashMap<>();
    private static final Map<String, String> lines = new LinkedHashMap<>();
    private static long last, lastLoop, lastPrint;

    public static void reset() {
        sections.clear();
        lines.clear();
        lines.put("loop", "");
        last = lastLoop = lastPrint = 0;
    }

    public static void loop() {
        long now = System.nanoTime();
        if (lastLoop != 0)
            add("loop", now - lastLoop);
        lastLoop = last = now;
    }

    public static void mark(String name) {
        long now = System.nanoTime();
        if (last != 0)
            add(name, now - last);
        last = now;
    }

    private static void add(String name, long nanos) {
        double[] samples = sections.get(name);
        if (samples == null) {
            samples = new double[size + 1];
            sections.put(name, samples);
        }
        int count = (int) samples[size];
        samples[count % size] = nanos / 1e6;
        samples[size] = count + 1;
        DataLog.put(name, nanos / 1e6);
    }

    public static void print(Telemetry telemetry) {
        long now = System.nanoTime();
        if (now - lastPrint > 250000000L) {
            lastPrint = now;
            for (Map.Entry<String, double[]> entry : sections.entrySet()) {
                double[] samples = entry.getValue();
                int count = Math.min((int) samples[size], size);
                double[] sorted = Arrays.copyOf(samples, count);
                Arrays.sort(sorted);
                double sum = 0;
                for (double value : sorted)
                    sum += value;
                String text = String.format("avg %.1f  p99 %.1f  max %.1f ms", sum / count, sorted[(int) (count * 0.99)], sorted[count - 1]);
                if (entry.getKey().equals("loop"))
                    text += String.format("  %.0f Hz", 1000 * count / sum);
                lines.put(entry.getKey(), text);
            }
        }
        for (Map.Entry<String, String> line : lines.entrySet())
            telemetry.addData(line.getKey(), line.getValue());
    }
}
