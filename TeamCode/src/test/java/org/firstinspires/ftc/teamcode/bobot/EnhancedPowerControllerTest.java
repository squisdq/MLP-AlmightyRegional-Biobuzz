package org.firstinspires.ftc.teamcode.bobot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Control.EnhancedPowerController;

public class EnhancedPowerControllerTest {
    private EnhancedPowerController controller() {
        return new EnhancedPowerController(0.005, 0.13, 0.00038, 160, 0.05, 0.5, 1);
    }

    @Test
    public void spinsUpFarBelowTarget() {
        EnhancedPowerController c = controller();
        assertEquals(1, c.calculate(0, 1400, 12), 1e-9);
        assertEquals(EnhancedPowerController.State.spinUp, c.getState());
    }

    @Test
    public void holdsNearTarget() {
        EnhancedPowerController c = controller();
        double power = c.calculate(1390, 1400, 12);
        assertEquals(EnhancedPowerController.State.hold, c.getState());
        assertTrue(power > 0 && power < 1);
    }

    @Test
    public void spinsDownAboveTarget() {
        EnhancedPowerController c = controller();
        assertEquals(0, c.calculate(1500, 1400, 12), 1e-9);
        assertEquals(EnhancedPowerController.State.spinDown, c.getState());
    }

    @Test
    public void staysInSpinDownWithHysteresis() {
        EnhancedPowerController c = controller();
        c.calculate(1500, 1400, 12);
        c.calculate(1440, 1400, 12);
        assertEquals(EnhancedPowerController.State.spinDown, c.getState());
        c.calculate(1420, 1400, 12);
        assertEquals(EnhancedPowerController.State.hold, c.getState());
    }

    @Test
    public void zeroTargetIsZeroPower() {
        assertEquals(0, controller().calculate(1000, 0, 12), 1e-9);
        assertEquals(0, controller().calculateIdle(1000, 0, 12), 1e-9);
    }

    @Test
    public void idleIsFeedforwardOnly() {
        assertEquals((0.13 + 0.00038 * 800) * 12 / 12.5, controller().calculateIdle(780, 800, 12.5), 1e-9);
    }
}
