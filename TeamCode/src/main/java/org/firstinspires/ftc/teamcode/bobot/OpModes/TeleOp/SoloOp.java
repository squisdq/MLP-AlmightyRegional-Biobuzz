package org.firstinspires.ftc.teamcode.bobot.OpModes.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Base.OpModeWrapper;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.BindMap;

@TeleOp(group = "!0TeleOp", name = "SoloPOP")
public class SoloOp extends OpModeWrapper {
    @Override
    protected void setup() {
        master.setSWM(false);

        binds.register("solo", new BindMap()
                .whileDown(pad1.rightTrigger, master.shoot())
                .onClick(pad1.rightBumper, master::toggleShooter)
                .onHold(pad1.rightBumper, master::killShooter)
                .onRise(pad1.start, master::resetPositionRight)
                .onRise(pad1.back, master::resetPositionLeft)
                .onRise(pad1.x, master::sweepTMode)
                .onRise(pad1.b, master::sweepGoal)
                .onRise(pad1.y, master::toggleArm)
                .onRise(pad1.a, () -> master.setTMode(TargetingSystem.tModes.rCentric))
                .onRise(pad1.dpadUp, master::toggleSWM));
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

        master.drive(true, pad1, pad1.rightStick.down);
    }
}
