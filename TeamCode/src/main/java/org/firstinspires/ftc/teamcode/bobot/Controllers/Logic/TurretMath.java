package org.firstinspires.ftc.teamcode.bobot.Controllers.Logic;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector2D;
import com.pedropathing.utils.Pair;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.AnisotropicLambertApproximator;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.MLPLut;

@Config
public class TurretMath {
    public static double turretX = -1.4761, turretY = 0;
    public static double kLatency = 0.05, kTurn = 0.1, brakeTime = 0.5, kMinSpeed = 4;

    private static final MLPLut airTimeLinear = MLPLut.builder()
            .add(40, 0.57).add(50, 0.64).add(64, 0.75).add(80, 0.87)
            .add(94, 0.98).add(108, 1.08).add(128, 1.23)
            .build();

    private static Pose shooterPose(Pose pose) {
        Vector2D offset = Vector2D.cartesian(turretX, turretY).rotate(pose.heading());
        return new Pose(pose.x() + offset.x(), pose.y() + offset.y(), pose.heading());
    }

    private static double angleTo(Pose hive, Pose shooter) {
        return Math.toDegrees(Math.atan2(hive.y() - shooter.y(), hive.x() - shooter.x()) - shooter.heading());
    }

    public static double calculateGoalCentricAngle(Follower follower, Pose hive) {
        return angleTo(hive, getFuturePose(follower, hive));
    }

    public static double calculateGoalCentricAngle(Pose pose, Vector2D vel, double omega, Pose hive) {
        return angleTo(hive, getFuturePose(pose, vel, omega, hive));
    }

    public static double calculateGoalCentricAngleWithoutSOTM(Follower follower, Pose hive) {
        return angleTo(hive, shooterPose(follower.pose()));
    }

    public static double calculateEndAngle(Pose end, Pose hive) {
        return angleTo(hive, shooterPose(end));
    }

    public static double calculateFieldCentricAngle(Follower follower, boolean right) {
        double heading = follower.pose().heading() + follower.velocity().omega * kTurn;
        return (right ? 90 : -90) - Math.toDegrees(heading);
    }

    public static double getDistance(Pose pose, Pose hive) {
        return Math.hypot(hive.x() - pose.x(), hive.y() - pose.y());
    }

    public static double getEndDistance(Pose end, Pose hive) {
        return getDistance(shooterPose(end), hive);
    }

    public static double getDistance(Follower follower, Pose hive) {
        return getDistance(shooterPose(follower.pose()), hive);
    }

    public static double getFutureDistance(Follower follower, Pose hive) {
        return getDistance(getFuturePose(follower, hive), hive);
    }

    public static Pose getFuturePose(Follower follower, Pose hive) {
        return getFuturePose(follower.pose(), follower.velocity().toVector2D(), follower.velocity().omega, hive);
    }

    public static Pose getFuturePose(Pose robot, Vector2D vel, double omega, Pose hive) {
        Pose pose = shooterPose(robot);
        double heading = pose.heading() + omega * kTurn;

        if (vel.magnitude() < kMinSpeed) return new Pose(pose.x(), pose.y(), heading);

        Pair<Vector2D, Vector2D> brake = AnisotropicLambertApproximator.project(vel.rotate(-pose.heading()), brakeTime);
        Vector2D disp = brake.first().rotate(pose.heading());
        Vector2D fieldVel = brake.second().rotate(pose.heading());
        double x = pose.x() + disp.x(), y = pose.y() + disp.y(), time = 0;

        for (int i = 0; i < 10; i++) {
            double dx = hive.x() - x - fieldVel.x() * time, dy = hive.y() - y - fieldVel.y() * time;
            time = airTimeLinear.get(Math.hypot(dx, dy)) + kLatency;
        }

        return new Pose(x + fieldVel.x() * time, y + fieldVel.y() * time, heading);
    }
}
