package org.firstinspires.ftc.teamcode.bobot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.ShotTable;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.MLPLut;

public class MLPLutTest {
    @Test
    public void hitsPointsAndInterpolates() {
        MLPLut lut = MLPLut.builder().add(0, 0).add(10, 100).build();
        assertEquals(0, lut.get(0), 1e-9);
        assertEquals(100, lut.get(10), 1e-9);
        assertEquals(50, lut.get(5), 1e-9);
        assertEquals(100, lut.get(20), 1e-9);
    }

    @Test
    public void shotTableIsMonotonic() {
        double last = 0;
        for (double d = 27; d <= 69; d += 0.5) {
            double f = ShotTable.flywheel.get(d, 20);
            assertTrue("flywheel drops at " + d, f >= last - 1e-9);
            last = f;
        }
    }

    @Test
    public void shotTableHoodInHoodRange() {
        for (double d = 20; d <= 120; d += 1) {
            double h = ShotTable.hood.get(d, 20);
            assertTrue("hood out of range at " + d + ": " + h, h >= 0.3 - 1e-9 && h <= 0.6);
        }
    }
}
