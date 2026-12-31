package org.firstinspires.ftc.teamcode.bobot.OpModes.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Base.OpModeWrapper;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.BindMap;

@TeleOp(group = "!0TeleOp", name = "SoloPOP")
public class SoloOp extends OpModeWrapper {
    @Override
    protected void setup() {
        robot.targeting.setSWM(false);

        binds.register("solo", new BindMap()
                .whileDown(pad1.rightTrigger, robot.shoot())
//                .onClick(pad1.rightBumper, robot::toggleShooter)
//                .onHold(pad1.rightBumper, robot::killShooter)
                .onRise(pad1.start, robot.drive::resetRight)
                .onRise(pad1.back, robot.drive::resetLeft)
                .onRise(pad1.x, robot.targeting::sweepMode)
                .onRise(pad1.b, robot.targeting::sweepGoal)
                .onRise(pad1.y, robot.pushBack::toggle)
                .onRise(pad1.a, () -> robot.targeting.setMode(TargetingSystem.tModes.rCentric))
                .onRise(pad1.dpadUp, robot.targeting::toggleSWM));
    }

    @Override
    protected void run() {
        robot.setIntake(pad1.leftTrigger.down ? 1 : pad1.leftBumper.down ? -MLPConstants.outtakePower : 0);
        robot.drive.drive(true, pad1, pad1.rightStick.down);
    }
}
