package org.firstinspires.ftc.teamcode.bobot.Controllers.Logic;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.PoseStorage;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.ShotTable;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DataLog;

public class TargetingSystem {
    public enum tModes { gCentric, fCentric, rCentric, pCentric }
    public enum sModes { lut, fixed, manual }

    private final Follower follower;

    private tModes mode = tModes.gCentric;
    private sModes sMode = sModes.lut;
    private boolean swmOn = true, far, fieldRight = true, hasHold;
    private double angle, distance, lutDistance, holdAngle, flywheel, hood;
    public double fixF = MLPConstants.fixF, fixHood = MLPConstants.fixHood;
    private Pose hive = PoseStorage.rightHivePoseNear;

    public TargetingSystem(Follower follower) {
        this.follower = follower;
    }

    public void update() {
        Pose pose = follower.pose();
        if (mode == tModes.pCentric) {
            Path path = follower.currentPath();
            pose = path != null ? path.endPose() : pose;
        }

        boolean right = mode == tModes.fCentric ? fieldRight : pose.y() < 72;
        hive = right
                ? far ? PoseStorage.rightHivePoseFar : PoseStorage.rightHivePoseNear
                : far ? PoseStorage.leftHivePoseFar : PoseStorage.leftHivePoseNear;

        switch (mode) {
            case gCentric:
                angle = swmOn
                        ? TurretMath.calculateGoalCentricAngle(follower, hive)
                        : TurretMath.calculateGoalCentricAngleWithoutSOTM(follower, hive);
                break;
            case pCentric:
                angle = TurretMath.calculateEndAngle(pose, hive);
                break;
            case fCentric:
                angle = TurretMath.calculateFieldCentricAngle(follower, fieldRight);
                break;
            default:
                angle = 0;
                break;
        }

        distance = mode == tModes.pCentric ? TurretMath.getEndDistance(pose, hive) : TurretMath.getDistance(follower, hive);
        Pose shot = mode == tModes.pCentric || !swmOn ? TurretMath.shooterPose(pose) : TurretMath.getFuturePose(follower, hive);
        double dx = Math.abs(hive.x() - shot.x()), dy = Math.abs(hive.y() - shot.y());
        lutDistance = Math.hypot(dx, dy);

        if (mode == tModes.gCentric) {
            if (distance >= MLPConstants.nearRadius || !hasHold) {
                holdAngle = angle;
                hasHold = true;
            }
            angle = holdAngle;
        }

        flywheel = sMode == sModes.lut ? ShotTable.flywheel.get(dx, dy) : fixF;
        hood = sMode == sModes.lut ? ShotTable.hood.get(dx, dy) : fixHood;

        Pose robot = follower.pose();
        DataLog.put("x", robot.x());
        DataLog.put("y", robot.y());
        DataLog.put("heading", robot.heading());
        DataLog.put("vx", follower.velocity().toVector2D().x());
        DataLog.put("vy", follower.velocity().toVector2D().y());
        DataLog.put("omega", follower.velocity().omega);
        DataLog.put("hiveX", hive.x());
        DataLog.put("hiveY", hive.y());
        DataLog.put("mode", mode.ordinal());
        DataLog.put("swm", swmOn);
        DataLog.put("lut", sMode == sModes.lut);
        DataLog.put("angle", angle);
        DataLog.put("lutDistance", lutDistance);
        DataLog.put("flywheel", flywheel);
        DataLog.put("hood", hood);
    }

    public double getAngle() {
        return angle;
    }

    public double getDistance() {
        return distance;
    }

    public double getFlywheel() {
        return flywheel;
    }

    public double getHood() {
        return hood;
    }

    public Pose getHive() {
        return hive;
    }

    public tModes getMode() {
        return mode;
    }

    public void setMode(tModes mode) {
        this.mode = mode;
        if (sMode != sModes.manual)
            sMode = mode == tModes.gCentric || mode == tModes.pCentric ? sModes.lut : sModes.fixed;
    }

    public void sweepMode() {
        setMode(mode == tModes.gCentric ? tModes.fCentric : tModes.gCentric);
    }

    public void toggleManual() {
        sMode = sMode == sModes.manual ? sModes.fixed : sModes.manual;
        setMode(mode);
    }

    public void setSWM(boolean on) {
        swmOn = on;
    }

    public void toggleSWM() {
        swmOn = !swmOn;
    }

    public void sweepGoal() {
        fieldRight = !fieldRight;
    }

    public void debug(Telemetry telemetry) {
        telemetry.addData("TS: mode", mode);
        telemetry.addData("TS: fieldRight", fieldRight);
        telemetry.addData("TS: distance", distance);
        Pose future = TurretMath.getFuturePose(follower, hive);
        telemetry.addData("TS: dx", hive.x() - future.x());
        telemetry.addData("TS: dy", hive.y() - future.y());
    }
}
