package org.firstinspires.ftc.teamcode.bobot.Utilities.Data;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.BilinearLut;

public class ShotTable {
    public static double x1 = 0, x2 = 20, x3 = 40, x4 = 55, x5 = 70;
    public static double y1 = 20, y2 = 30, y3 = 40;

    public static final BilinearLut flywheel = BilinearLut.builder()
            .add(x1, y1, 1270).add(x2, y1, 1310).add(x3, y1, 1340).add(x4, y1, 1380).add(x5, y1, 1440)
            .add(x1, y2, 1320).add(x2, y2, 1320).add(x3, y2, 1340).add(x4, y2, 1400).add(x5, y2, 1460)
            .add(x1, y3, 1330).add(x2, y3, 1340).add(x3, y3, 1380).add(x4, y3, 1430).add(x5, y3, 1480)
            .allowExtrapolation()
            .build();

    public static final BilinearLut hood = BilinearLut.builder()
            .add(x1, y1, 0.65).add(x2, y1, 0.58).add(x3, y1, 0.54).add(x4, y1, 0.50)
            .add(x1, y2, 0.59).add(x2, y2, 0.56).add(x3, y2, 0.54).add(x4, y2, 0.50)
            .add(x1, y3, 0.55).add(x2, y3, 0.54).add(x3, y3, 0.50).add(x4, y3, 0.50)
            .build();
}
