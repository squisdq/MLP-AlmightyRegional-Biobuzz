package org.firstinspires.ftc.teamcode.bobot;

import static org.junit.Assert.assertEquals;

import com.pedropathing.math.Pose;
import com.pedropathing.math.Vector2D;

import org.junit.Before;
import org.junit.Test;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TurretMath;

public class TurretMathTest {
    @Before
    public void center() {
        TurretMath.turretX = 0;
        TurretMath.turretY = 0;
    }

    @Test
    public void aimsStraightAhead() {
        assertEquals(0, TurretMath.calculateEndAngle(new Pose(0, 0, 0), new Pose(50, 0)), 1e-9);
    }

    @Test
    public void aimsLeftAndRight() {
        assertEquals(90, TurretMath.calculateEndAngle(new Pose(0, 0, 0), new Pose(0, 50)), 1e-9);
        assertEquals(-90, TurretMath.calculateEndAngle(new Pose(0, 0, 0), new Pose(0, -50)), 1e-9);
    }

    @Test
    public void accountsForRobotHeading() {
        assertEquals(0, TurretMath.calculateEndAngle(new Pose(0, 0, Math.PI / 2), new Pose(0, 50)), 1e-9);
    }

    @Test
    public void distanceIsEuclidean() {
        assertEquals(50, TurretMath.getEndDistance(new Pose(0, 0, 0), new Pose(30, 40)), 1e-9);
    }

    @Test
    public void slowRobotHasNoLead() {
        Pose future = TurretMath.getFuturePose(new Pose(10, 20, 0), Vector2D.cartesian(1, 0), 0, new Pose(60, 20));
        assertEquals(10, future.x(), 1e-9);
        assertEquals(20, future.y(), 1e-9);
    }

    @Test
    public void movingRobotLeadsAlongVelocity() {
        Pose future = TurretMath.getFuturePose(new Pose(10, 20, 0), Vector2D.cartesian(0, 30), 0, new Pose(60, 20));
        assertEquals(10, future.x(), 1e-6);
        assertEquals(true, future.y() > 20);
    }
}
