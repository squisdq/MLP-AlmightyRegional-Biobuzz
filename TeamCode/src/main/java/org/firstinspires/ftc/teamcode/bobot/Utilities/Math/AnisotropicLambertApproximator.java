package org.firstinspires.ftc.teamcode.bobot.Utilities.Math;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.math.Vector2D;
import com.pedropathing.utils.Pair;

@Config
public class AnisotropicLambertApproximator {
    public static double ax = 0.0019263868520606499, bx = 0.13145535555295976;
    public static double ay = -7.24978889868451E-4, by = 0.22076933471551685;

    public static Pair<Vector2D, Vector2D> project(Vector2D bodyVel, double dt) {
        double nx = decay(ax, bx, bodyVel.x(), dt);
        double ny = decay(ay, by, bodyVel.y(), dt);
        return Pair.of(
                Vector2D.cartesian(distance(ax, bx, bodyVel.x(), nx), distance(ay, by, bodyVel.y(), ny)),
                Vector2D.cartesian(nx, ny));
    }

    private static double distance(double a, double b, double v, double next) {
        return b * (v - next) + a * (v * Math.abs(v) - next * Math.abs(next));
    }

    private static double decay(double a, double b, double v, double dt) {
        if (Math.abs(a) < 1e-9) return v * Math.exp(-dt / b);
        double alpha = 2 * a / b;
        double x = alpha * Math.abs(v);
        x *= Math.exp(x - dt / b);
        double w = Math.log1p(x);
        for (int i = 0; i < 4; i++) {
            double ew = Math.exp(w);
            double f = w * ew - x;
            w -= f / (ew * (w + 1) - (w + 2) * f / (2 * w + 2));
        }
        return Math.signum(v) * w / alpha;
    }
}
