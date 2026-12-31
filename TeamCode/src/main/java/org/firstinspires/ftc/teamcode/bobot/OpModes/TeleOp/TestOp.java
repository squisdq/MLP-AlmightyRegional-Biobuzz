package org.firstinspires.ftc.teamcode.bobot.OpModes.TeleOp;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Base.OpModeWrapper;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.BindMap;

@Config
@TeleOp(group = "!1TeleOp", name = "TestPOP")
public class TestOp extends OpModeWrapper {
    public static double speed = 1320, angle = 0.5;

    @Override
    protected void setup() {
        robot.targeting.toggleManual();

        binds.register("test", new BindMap()
                .whileDown(pad1.rightTrigger, robot.shoot())
//                .onClick(pad1.rightBumper, robot::toggleShooter)
//                .onHold(pad1.rightBumper, robot::killShooter)
                .onRise(pad1.start, robot.drive::resetRight)
                .onRise(pad1.back, robot.drive::resetLeft)
                .onRise(pad1.x, robot.targeting::sweepMode)
                .onRise(pad1.b, robot.targeting::sweepGoal)
                .onRise(pad1.y, robot.pushBack::toggle)
                .onRise(pad1.a, () -> robot.targeting.setMode(TargetingSystem.tModes.rCentric))
                .onRise(pad1.leftStick, robot.targeting::toggleManual)
                .onRise(pad1.dpadUp, robot.targeting::toggleSWM));
    }

    @Override
    protected void run() {
        robot.setIntake(pad1.leftTrigger.down ? 1 : pad1.leftBumper.down ? -MLPConstants.outtakePower : 0);
        robot.targeting.fixF = speed;
        robot.targeting.fixHood = angle;
        robot.drive.drive(true, pad1, pad1.rightStick.down);
    }
}
