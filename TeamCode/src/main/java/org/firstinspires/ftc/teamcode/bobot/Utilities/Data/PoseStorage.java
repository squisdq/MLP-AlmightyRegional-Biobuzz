package org.firstinspires.ftc.teamcode.bobot.Utilities.Data;

import com.pedropathing.math.Pose;


public class PoseStorage {
    public static Pose startPose = new Pose(0, 0, 0);

    public static final Pose rightHivePoseNear = new Pose(57, 55);
    public static final Pose leftHivePoseNear = new Pose(60, 84);
    public static final Pose rightHivePoseFar = new Pose(57.7, 54.9);
    public static final Pose leftHivePoseFar = new Pose((57.7 + 1), (141.5 - 3 - 54.9));
    public static final Pose rightResetPose = new Pose(8.8, 6.7, 0);
    public static final Pose leftResetPose = new Pose(6.1, 135, 0);
}