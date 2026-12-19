package org.firstinspires.ftc.teamcode.bobot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles.ExponentialProfile;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles.LinearProfile;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles.MotionProfile;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles.SCurveProfile;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Profiles.TrapezoidProfile;

public class ProfilesTest {
    private static final double dt = 0.01;

    private static double[] run(MotionProfile profile, double target, int steps) {
        profile.reset(0);
        double over = 0, maxVel = 0, lastVel = 0, maxAcc = 0;
        for (int i = 0; i < steps; i++) {
            profile.update(target, dt);
            over = Math.max(over, profile.pos() - target);
            maxVel = Math.max(maxVel, Math.abs(profile.vel()));
            maxAcc = Math.max(maxAcc, Math.abs(profile.vel() - lastVel) / dt);
            lastVel = profile.vel();
        }
        return new double[]{profile.pos(), over, maxVel, maxAcc};
    }

    @Test
    public void linearReachesTargetAtMaxVel() {
        double[] r = run(new LinearProfile(450), 180, 100);
        assertEquals(180, r[0], 1e-6);
        assertTrue(r[2] <= 450 + 1e-6);
    }

    @Test
    public void trapezoidRespectsLimitsWithoutOvershoot() {
        double[] r = run(new TrapezoidProfile(450, 3000), 180, 100);
        assertEquals(180, r[0], 1e-6);
        assertEquals(0, r[1], 1e-6);
        assertTrue(r[2] <= 450 + 1e-6);
    }

    @Test
    public void sCurveReachesTargetWithoutOvershoot() {
        double[] r = run(new SCurveProfile(450, 3000, 30000), 180, 200);
        assertEquals(180, r[0], 1e-6);
        assertEquals(0, r[1], 1e-6);
        assertTrue(r[2] <= 450 + 1e-6);
    }

    @Test
    public void exponentialApproachesTarget() {
        double[] r = run(new ExponentialProfile(0.1), 180, 200);
        assertEquals(180, r[0], 0.1);
        assertEquals(0, r[1], 1e-9);
    }

    @Test
    public void timedSampleDoesNotChangeState() {
        TrapezoidProfile profile = new TrapezoidProfile(450, 3000);
        profile.reset(10);
        double mid = profile.at(0, 180, 0.2);
        assertTrue(mid > 0 && mid < 180);
        assertEquals(10, profile.pos(), 1e-9);
        assertEquals(180, profile.at(0, 180, 2), 1e-6);
    }
}
