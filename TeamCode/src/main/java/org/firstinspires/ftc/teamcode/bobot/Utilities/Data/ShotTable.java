package org.firstinspires.ftc.teamcode.bobot.Utilities.Data;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.BilinearLut;

public class ShotTable {
    public static double x1 = 20, x2 = 25, x3 = 35;
    public static double y1 = 0, y2 = 20, y3 = 40, y4 = 60;

    public static final BilinearLut flywheel = BilinearLut.builder()
            .add(x1, y1, 1170).add(x2, y1, 1237).add(x3, y1, 1305)
            .add(x1, y2, 1237).add(x2, y2, 1264).add(x3, y2, 1321)
            .add(x1, y3, 1305).add(x2, y3, 1321).add(x3, y3, 1362)
            .add(x1, y4, 1373).add(x2, y4, 1385).add(x3, y4, 1423)
            .allowExtrapolation()
            .build();

    public static final BilinearLut hood = BilinearLut.builder()
            .add(x1, y1, 0.58).add(x2, y1, 0.447).add(x3, y1, 0.335)
            .add(x1, y2, 0.447).add(x2, y2, 0.391).add(x3, y2, 0.319)
            .add(x1, y3, 0.335).add(x2, y3, 0.319).add(x3, y3, 0.3)
            .add(x1, y4, 0.3).add(x2, y4, 0.3).add(x3, y4, 0.3)
            .build();
}
