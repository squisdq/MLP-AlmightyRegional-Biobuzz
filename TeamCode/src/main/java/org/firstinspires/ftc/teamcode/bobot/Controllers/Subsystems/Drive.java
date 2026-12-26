package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.PoseStorage;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.MLPGamepad;

public class Drive {
    public final Follower follower;

    public Drive(Follower follower) {
        this.follower = follower;
    }

    public void drive(boolean fieldCentric, MLPGamepad pad, boolean slow) {
        drive(fieldCentric, pad, slow ? MLPConstants.slowModeK : 1);
    }

    public void driveAnalog(boolean fieldCentric, MLPGamepad pad) {
        drive(fieldCentric, pad, 1 - (1 - MLPConstants.slowModeK) * pad.gamepad.right_trigger);
    }

    private void drive(boolean fieldCentric, MLPGamepad pad, double k) {
        double forward = -pad.leftY * k, strafe = -pad.leftX * k, turn = -pad.rightX * k * MLPConstants.turnK;
        if (fieldCentric)
            follower.manual(ManualDrive.fieldCentric(forward, strafe, turn, follower.pose().heading()));
        else
            follower.manual(forward, strafe, turn);
    }

    public void resetRight() {
        follower.setPose(PoseStorage.rightResetPose);
    }

    public void resetLeft() {
        follower.setPose(PoseStorage.leftResetPose);
    }

    public void debug(Telemetry telemetry) {
        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());
    }
}
