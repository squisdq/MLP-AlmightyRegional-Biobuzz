package org.firstinspires.ftc.teamcode.bobot.OpModes.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Base.OpModeWrapper;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.BindMap;

@TeleOp(group = "!0TeleOp", name = "DuoPOP")
public class DuoOp extends OpModeWrapper {
    private boolean field = true;

    @Override
    protected void setup() {
        master.setSWM(false);

        binds.register("duo", new BindMap()
                .whileDown(pad2.rightTrigger, master.shoot())
                .onClick(pad2.rightBumper, master::toggleShooter)
                .onHold(pad2.rightBumper, master::killShooter)
                .onRise(pad1.start, master::resetPositionRight)
                .onRise(pad1.back, master::resetPositionLeft)
                .onRise(pad2.x, master::sweepTMode)
                .onRise(pad2.b, master::sweepGoal)
                .onRise(pad2.y, master::toggleArm)
                .onRise(pad2.a, () -> master.setTMode(TargetingSystem.tModes.rCentric))
                .onRise(pad2.dpadUp, master::toggleSWM)
                .onRise(pad2.leftStick, () -> field = !field));
    }

    @Override
    protected void run() {
        if (pad1.leftTrigger.down)
            master.intake();
        else if (pad1.leftBumper.down)
            master.outtake();
        else if (!master.isShooting())
            master.stopIntake();

        if (master.getSOn())
            gamepad1.rumble(100);
        if (master.getSOn() && master.atTarget())
            gamepad2.rumble(100);

        master.driveAnalog(field, pad1);
    }
}
