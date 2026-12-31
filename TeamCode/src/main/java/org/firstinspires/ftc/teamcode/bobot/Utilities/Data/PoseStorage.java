package org.firstinspires.ftc.teamcode.bobot.Utilities.Data;

import com.pedropathing.math.Pose;


public class PoseStorage {
    public static Pose startPose = new Pose(0, 0, 0);

    public static final Pose rightHivePoseNear = new Pose(58.4, 53.0);
    public static final Pose leftHivePoseNear = new Pose((57.7 + 3), (141.5 - 2.3 - 54.9));
    public static final Pose rightHivePoseFar = new Pose(58.9, 54.9);
    public static final Pose leftHivePoseFar = new Pose((57.7 + 2), (141.5 - 3 - 54.9));
    public static final Pose rightResetPose = new Pose(6.48, 10.8, 0);
    public static final Pose leftResetPose = new Pose(7.71, 133.2, 0);
}