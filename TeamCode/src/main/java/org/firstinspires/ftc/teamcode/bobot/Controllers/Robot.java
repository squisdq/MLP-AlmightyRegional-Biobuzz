package org.firstinspires.ftc.teamcode.bobot.Controllers;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.onInterrupt;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.PushBack.flowerPos;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.StateMachine;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Drive;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Blocker;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Hood;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Shooter;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Turret;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.BallDetector;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.DropDown;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.Feedback;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.Intake;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.PushBack;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DataLog;

import java.util.Arrays;
import java.util.List;

public class Robot {
    public final Intake intake;
    public final Shooter shooter;
    public final Blocker blocker;
    public final PushBack pushBack;
    public final DropDown dropDown;
    public final Turret turret;
    public final Hood hood;
    public final Feedback feedback;
    public final BallDetector detector;
    public final TargetingSystem targeting;
    public final Drive drive;
    public final StateMachine states = new StateMachine();
    private final List<Subsystem> subsystems;

    private boolean wasReady;

    public Robot(HardwareMap hMap, Follower follower) {
        intake = new Intake(hMap);
        shooter = new Shooter(hMap);
        blocker = new Blocker(hMap);
        pushBack = new PushBack(hMap);
        dropDown = new DropDown(hMap);
        turret = new Turret(hMap);
        hood = new Hood(hMap);
        feedback = new Feedback(hMap);
        detector = new BallDetector(hMap);
        subsystems = Arrays.asList(detector, intake, shooter, blocker, pushBack, dropDown, turret, hood, feedback);
        targeting = new TargetingSystem(follower);
        targeting.setMode(TargetingSystem.tModes.gCentric);
        drive = new Drive(follower);
    }

    public void initServo() {
        pushBack.write();
        dropDown.write();
        blocker.write();
        feedback.write();
    }

    public void setIntake(double power) {
        states.setIntake(power);
    }

    public void setShooter(boolean on) {
        states.setShooter(on);
    }

    public boolean atTarget() {
        return shooter.atTarget();
    }

    public boolean ready() {
        return states.isShooterOn() && shooter.atTarget() && turret.ready();
    }

    public Command shoot() {
        return race(
                sequential(
                        instant(states::open),
                        blocker.open(),
                        infinite(states::shoot)
                ),
                onInterrupt(() -> {
                    states.stopShoot();
                    blocker.setBlockPos();
                })
        ).requiring(intake, blocker);
    }

    public void update() {
        for (Subsystem subsystem : subsystems)
            subsystem.read();
        targeting.update();
        turret.setAngle(targeting.getAngle());

        if (detector.isFull() && !states.isFull())
            feedback.full();
        states.setFull(detector.isFull());

        intake.setPower(states.getIntakePower());
        if (pushBack.getPos() == flowerPos)
            dropDown.setMidPos();
        else if (states.isPanelDown())
            dropDown.setDownPos();
        else
            dropDown.setUpPos();

        MLPConstants.shootPower = drive.follower.pose().x() > 20 ? 0.7 : 0.5;

        if (states.isShooterOn()) {
            shooter.setTarget(targeting.getFlywheel());
            hood.setPos(targeting.getHood());
            feedback.setColor(ready() ? Feedback.Color.GREEN : Feedback.Color.BLUE);
        } else {
            shooter.setIdle(MLPConstants.idleF);
            feedback.setColor(Feedback.Color.VIOLET);
        }

//        boolean ready = ready();
//        if (ready && !wasReady)
//            feedback.ready();
//        wasReady = ready;

        DataLog.put("flywheelActual", shooter.getVelocity());
        DataLog.put("full", detector.isFull());
        DataLog.put("state", states.getState().ordinal());

        for (Subsystem subsystem : subsystems)
            subsystem.write();
    }

    public void debug(Telemetry telemetry) {
        telemetry.addLine("Bismillah");
        drive.debug(telemetry);
        targeting.debug(telemetry);
        shooter.debug(telemetry);
        turret.debug(telemetry);
        detector.debug(telemetry);
    }
}
