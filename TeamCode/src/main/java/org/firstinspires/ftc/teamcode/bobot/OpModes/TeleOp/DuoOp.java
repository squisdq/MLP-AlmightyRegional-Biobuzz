package org.firstinspires.ftc.teamcode.bobot.OpModes.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Base.OpModeWrapper;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.BindMap;

@TeleOp(group = "!0TeleOp", name = "DuoPOP")
public class DuoOp extends OpModeWrapper {
    private boolean field = true;

    @Override
    protected void setup() {
        robot.targeting.setSWM(false);

        binds.register("duo", new BindMap()
                .whileDown(pad2.rightTrigger, robot.shoot())
                .onClick(pad2.rightBumper, robot::toggleShooter)
                .onHold(pad2.rightBumper, robot::killShooter)
                .onRise(pad1.start, robot.drive::resetRight)
                .onRise(pad1.back, robot.drive::resetLeft)
                .onRise(pad2.x, robot.targeting::sweepMode)
                .onRise(pad2.b, robot.targeting::sweepGoal)
                .onRise(pad2.y, robot.pushBack::toggle)
                .onRise(pad2.a, () -> robot.targeting.setMode(TargetingSystem.tModes.rCentric))
                .onRise(pad2.dpadUp, robot.targeting::toggleSWM)
                .onRise(pad2.leftStick, () -> field = !field));
    }

    @Override
    protected void run() {
        robot.setIntake(pad1.leftTrigger.down ? 1 : pad1.leftBumper.down ? -MLPConstants.outtakePower : 0);
        robot.drive.driveAnalog(field, pad1);
    }
}
