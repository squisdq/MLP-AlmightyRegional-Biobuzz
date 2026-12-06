package org.firstinspires.ftc.teamcode.bobot.Utilities.Math;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector2D;
import com.pedropathing.utils.Pair;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.PoseStorage;

@Config
public class TurretMath {
    public static double turretX = 0, turretY = 0;
    public static double kLatency = 0.05, kTurn = 0.1, brakeTime = 0.5, kMinSpeed = 4;
    public static boolean right = true, far = false, bilinear = false;

//    private static final BilinearLut airTimeBilinear = BilinearLut.builder()
//            .add(0, 0, 0.26).add(50, 0, 0.64).add(100, 0, 1.02)
//            .add(0, 40, 0.57).add(50, 40, 0.75).add(100, 40, 1.08)
//            .add(0, 80, 0.87).add(50, 80, 0.98).add(100, 80, 1.23)
//            .build();

    private static final MLPLut airTimeLinear = MLPLut.builder()
            .add(40, 0.57).add(50, 0.64).add(64, 0.75).add(80, 0.87)
            .add(94, 0.98).add(108, 1.08).add(128, 1.23)
            .build();

    private static Pose getHive() {
        if (right)
            return far ? PoseStorage.rightHivePoseFar : PoseStorage.rightHivePoseNear;
        return far ? PoseStorage.leftHivePoseFar : PoseStorage.leftHivePoseNear;
    }

    private static Pose shooterPose(Pose pose) {
        Vector2D offset = Vector2D.cartesian(turretX, turretY).rotate(pose.heading());
        return new Pose(pose.x() + offset.x(), pose.y() + offset.y(), pose.heading());
    }

    public static double calculateGoalCentricAngle(Follower follower) {
        right = follower.pose().y() < 72;
        Pose hive = getHive();
        Pose futurePose = getFuturePose(follower);
        return Math.toDegrees(Math.atan2(hive.y() - futurePose.y(), hive.x() - futurePose.x()) - futurePose.heading());
    }

    public static double calculateGoalCentricAngleWithoutSOTM(Follower follower) {
        right = follower.pose().y() < 72;
        Pose hive = getHive();
        Pose rPose = shooterPose(follower.pose());
        return Math.toDegrees(Math.atan2(hive.y() - rPose.y(), hive.x() - rPose.x()) - rPose.heading());
    }

    public static double calculateEndAngle(Pose end) {
        right = end.y() < 72;
        Pose hive = getHive();
        Pose shooter = shooterPose(end);
        return Math.toDegrees(Math.atan2(hive.y() - shooter.y(), hive.x() - shooter.x()) - shooter.heading());
    }

    public static double calculateFieldCentricAngle(Follower follower) {
        double heading = follower.pose().heading() + follower.velocity().omega * kTurn;
        return (right ? 90 : -90) - Math.toDegrees(heading);
    }

    public static double getRobotCentricAngle() {
        return 0;
    }

    public static double getEndDistance(Pose end) {
        Pose hive = getHive();
        Pose shooter = shooterPose(end);
        return Math.hypot(hive.x() - shooter.x(), hive.y() - shooter.y());
    }

    public static double getFutureDistance(Follower follower) {
        Pose hive = getHive();
        Pose shooter = getFuturePose(follower);
        return Math.hypot(hive.x() - shooter.x(), hive.y() - shooter.y());
    }

    public static double getDistance(Follower follower) {
        Pose hive = getHive();
        Pose shooter = shooterPose(follower.pose());
        return Math.hypot(hive.x() - shooter.x(), hive.y() - shooter.y());
    }

    public static Pose getFuturePose(Follower follower) {
        Pose hive = getHive();
        Pose pose = shooterPose(follower.pose());
        Vector2D vel = follower.velocity().toVector2D();
        double heading = pose.heading() + follower.velocity().omega * kTurn;

        if (vel.magnitude() < kMinSpeed) return new Pose(pose.x(), pose.y(), heading);

        Pair<Vector2D, Vector2D> brake = AnisotropicLambertApproximator.project(vel.rotate(-pose.heading()), brakeTime);
        Vector2D disp = brake.first().rotate(pose.heading());
        Vector2D fieldVel = brake.second().rotate(pose.heading());
        double x = pose.x() + disp.x(), y = pose.y() + disp.y(), time = 0;

        for (int i = 0; i < 10; i++) {
            double dx = hive.x() - x - fieldVel.x() * time, dy = hive.y() - y - fieldVel.y() * time;
            time = (airTimeLinear.get(Math.hypot(dx, dy))) + kLatency;
        }

        return new Pose(x + fieldVel.x() * time, y + fieldVel.y() * time, heading);
    }

    public static double dX(Follower follower) {
        return getHive().x() - getFuturePose(follower).x();
    }

    public static double dY(Follower follower) {
        return getHive().y() - getFuturePose(follower).y();
    }
}
