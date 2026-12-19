package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.onInterrupt;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Blocker;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Hood;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Shooter;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.DropDown;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.Feedback;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.Intake;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.PushBack;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.MLPGamepad;

import java.util.Arrays;
import java.util.List;

@Config
@TeleOp(group = "!1Tests", name = "ToolTest")
public class ToolTest extends OpMode {
    public static double speed = 1800, angle = 0.3;

    private Intake intake;
    private Shooter shooter;
//    private Blocker blocker;
//    private PushBack pushBack;
//    private DropDown dropDown;
//    private Hood hood;
//    private Feedback feedback;
    private List<Subsystem> subsystems;
    private List<LynxModule> hubs;
    private MultipleTelemetry multipleTelemetry;
    private MLPGamepad pad;
    private Command shoot;
    private boolean on, killed;

    @Override
    public void init() {
        Scheduler.reset();
        intake = new Intake(hardwareMap);
        shooter = new Shooter(hardwareMap);
//        blocker = new Blocker(hardwareMap);
//        pushBack = new PushBack(hardwareMap);
//        dropDown = new DropDown(hardwareMap);
//        hood = new Hood(hardwareMap);
//        feedback = new Feedback(hardwareMap);
//        feedback.setGamepads(gamepad1);
        subsystems = Arrays.asList(intake, shooter);

        hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs)
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        shoot = race(
                sequential(
                        instant(() -> intake.setPower(0)),
//                        blocker.open(),
                        infinite(() -> intake.setPower(MLPConstants.shootPower))
                ),
                onInterrupt(() -> {
                    intake.setPower(0);
//                    blocker.setBlockPos();
                })
        );

//        pushBack.write();
//        dropDown.write();
//        blocker.write();

        pad = new MLPGamepad(gamepad1);
        multipleTelemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }

    @Override
    public void loop() {
        for (LynxModule hub : hubs)
            hub.clearBulkCache();
        for (Subsystem subsystem : subsystems)
            subsystem.read();
        pad.update();

        if (pad.rightTrigger.rising && on && !killed)
            shoot.schedule();
        if (pad.rightTrigger.falling)
            shoot.cancel();

        if (!shoot.isScheduled())
            intake.setPower(pad.leftTrigger.down ? 1 : pad.leftBumper.down ? -MLPConstants.outtakePower : 0);

        if (pad.rightBumper.click) {
            on = killed || !on;
            killed = false;
        }
        if (pad.rightBumper.hold) {
            killed = true;
//            feedback.killed();
        }
//        if (pad.y.rising)
////            pushBack.setUpPos();
//        if (pad.a.rising)
////            pushBack.setFlowerPos();

        Scheduler.execute();

//        if (intake.getPower() != 0 || shoot.isScheduled())
//            dropDown.setDownPos();
//        else
//            dropDown.setUpPos();

        if (killed)
            shooter.setIdle(0);
        else if (!on)
            shooter.setIdle(MLPConstants.idleF);
        else {
            shooter.setTarget(speed);
//            hood.setPos(angle);
        }
//        feedback.setColor(killed ? Feedback.Color.RED : !on ? Feedback.Color.VIOLET : shooter.atTarget() ? Feedback.Color.GREEN : Feedback.Color.BLUE);

        for (Subsystem subsystem : subsystems) {
            subsystem.write();
            subsystem.debug(multipleTelemetry);
        }
        multipleTelemetry.update();
    }
}
