package org.firstinspires.ftc.teamcode.bobot.Utilities.Data;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.MLPLut;

public class ShotTable {
    public static final MLPLut flywheel = MLPLut.builder()
            .add(27, 1260)
            .add(33, 1280)
            .add(50, 1340)
            .add(56, 1360)
            .add(62, 1380)
            .add(69, 1410)
            .allowExtrapolation(true)
            .build();

    public static final MLPLut hood = MLPLut.builder()
            .add(27, 0.4)
            .add(33, 0.36)
            .add(50, 0.3)
            .add(62, 0.3)
            .add(69, 0.3)
            .allowExtrapolation(true)
            .build();
}
