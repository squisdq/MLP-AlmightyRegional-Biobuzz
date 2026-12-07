package org.firstinspires.ftc.teamcode.bobot.Controllers.Logic;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.bobot.Controllers.MasterController.tModes;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.TurretMath;

public class TurretAimer {
    private final Follower follower;

    private tModes mode = tModes.gCentric;
    private boolean swmOn = true;

    private double angle, distance, holdAngle, futureDistance;
    private boolean hasHold, futureValid;
    private Pose endPose;

    public TurretAimer(Follower follower) {
        this.follower = follower;
        TurretMath.right = true;
    }

    public void update() {
        switch (mode) {
            case gCentric:
                angle = swmOn
                        ? TurretMath.calculateGoalCentricAngle(follower)
                        : TurretMath.calculateGoalCentricAngleWithoutSOTM(follower);
                break;
            case pCentric:
                Path path = follower.currentPath();
                endPose = path != null ? path.endPose() : follower.pose();
                angle = TurretMath.calculateEndAngle(endPose);
                break;
            case fCentric:
                angle = TurretMath.calculateFieldCentricAngle(follower);
                break;
            default:
                angle = TurretMath.getRobotCentricAngle();
                break;
        }

        distance = mode == tModes.pCentric ? TurretMath.getEndDistance(endPose) : TurretMath.getDistance(follower);
        futureValid = false;

        if (mode == tModes.gCentric) {
            if (distance >= MLPConstants.nearRadius || !hasHold) {
                holdAngle = angle;
                hasHold = true;
            }
            angle = holdAngle;
        }
    }

    public double getAngle() {
        return angle;
    }

    public double getDistance() {
        return distance;
    }

    public double getFutureDistance() {
        if (!futureValid) {
            futureDistance = TurretMath.getFutureDistance(follower);
            futureValid = true;
        }
        return futureDistance;
    }

    public double getLutDistance() {
        return mode == tModes.pCentric || !swmOn ? distance : getFutureDistance();
    }

    public void setMode(tModes mode) {
        this.mode = mode;
    }

    public tModes getMode() {
        return mode;
    }

    public void sweepMode() {
        mode = mode == tModes.gCentric ? tModes.fCentric : tModes.gCentric;
    }

    public void setSWM(boolean on) {
        swmOn = on;
    }

    public void toggleSWM() {
        swmOn = !swmOn;
    }

    public boolean isSWMOn() {
        return swmOn;
    }

    public void sweepGoal() {
        TurretMath.right = !TurretMath.right;
    }

    public void sweepAim() {
        TurretMath.far = !TurretMath.far;
    }
}
