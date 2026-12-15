package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Base.OpModeWrapper;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.BindMap;

@Config
@TeleOp(group = "!1Tests", name = "TestPOP")
public class TestOp extends OpModeWrapper {
    public static double speed = 1800, angle = 0.27;

    @Override
    protected void setup() {
        master.toggleManual();

        binds.register("test", new BindMap()
                .whileDown(pad1.rightTrigger, master.shoot())
                .onClick(pad1.rightBumper, master::toggleShooter)
                .onHold(pad1.rightBumper, master::killShooter)
                .onRise(pad1.start, master::resetPositionRight)
                .onRise(pad1.back, master::resetPositionLeft)
                .onRise(pad1.x, master::sweepTMode)
                .onRise(pad1.b, master::sweepGoal)
                .onRise(pad1.y, master::toggleArm)
                .onRise(pad1.a, () -> master.setTMode(TargetingSystem.tModes.rCentric))
                .onRise(pad1.leftStick, master::toggleManual)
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

        master.setFixF(speed);
        master.setFixH(angle);
        master.drive(true, pad1, pad1.rightStick.down);
    }
}
