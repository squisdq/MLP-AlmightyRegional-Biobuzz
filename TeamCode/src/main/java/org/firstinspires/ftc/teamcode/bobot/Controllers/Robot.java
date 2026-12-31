package org.firstinspires.ftc.teamcode.bobot.Controllers;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.onInterrupt;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.DropDown.midPos;
import static org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.PushBack.flowerPos;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Drive;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Blocker;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Hood;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Shooter;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Turret;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.DropDown;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.Feedback;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.Intake;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.PushBack;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DataLog;

import java.util.Arrays;
import java.util.List;

public class Robot {
    public enum State { intake, drive2shoot, shoot }

    public final Intake intake;
    public final Shooter shooter;
    public final Blocker blocker;
    public final PushBack pushBack;
    public final DropDown dropDown;
    public final Turret turret;
    public final Hood hood;
    public final Feedback feedback;
    public final TargetingSystem targeting;
    public final Drive drive;
    private final List<Subsystem> subsystems;

    private State state = State.intake;
    private boolean killed, feeding, wasReady;
    private double intakeRequest;

    public Robot(HardwareMap hMap, Follower follower) {
        intake = new Intake(hMap);
        shooter = new Shooter(hMap);
        blocker = new Blocker(hMap);
        pushBack = new PushBack(hMap);
        dropDown = new DropDown(hMap);
        turret = new Turret(hMap);
        hood = new Hood(hMap);
        feedback = new Feedback(hMap);
        subsystems = Arrays.asList(intake, shooter, blocker, pushBack, dropDown, turret, hood, feedback);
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
        intakeRequest = power;
    }

    public void setShooter(boolean on) {
        if (on) {
            killed = false;
            if (state == State.intake)
                state = State.drive2shoot;
        } else if (!killed && state == State.drive2shoot)
            state = State.intake;
    }

    public void toggleShooter() {
        setShooter(killed || state == State.intake);
    }

    public void killShooter() {
        killed = true;
        feedback.killed();
    }

    public boolean isShooterOn() {
        return !killed && state != State.intake;
    }

    public boolean atTarget() {
        return shooter.atTarget();
    }

    public boolean ready() {
        return isShooterOn() && shooter.atTarget() && turret.ready();
    }

    public State getState() {
        return state;
    }

    public Command shoot() {
        return race(
                sequential(
                        waitUntil(this::isShooterOn),
                        instant(() -> state = State.shoot),
                        blocker.open(),
                        infinite(() -> feeding = true)
                ),
                onInterrupt(this::afterShoot)
        ).requiring(intake, blocker);
    }

    private void afterShoot() {
        feeding = false;
        intakeRequest = 0;
        if (state == State.shoot)
            state = State.drive2shoot;
        blocker.setBlockPos();
    }

    public void update() {
        for (Subsystem subsystem : subsystems)
            subsystem.read();
        targeting.update();

        double power = state == State.shoot ? (feeding ? MLPConstants.shootPower : 0) : intakeRequest;
        intake.setPower(power);
        if (power != 0 || state == State.shoot && pushBack.getPos() != flowerPos)
            dropDown.setDownPos();
        else if(pushBack.getPos() == flowerPos){
            dropDown.setMidPos();
        }
        else
            dropDown.setUpPos();

        if(drive.follower.pose().x() > 20)
            MLPConstants.shootPower = 0.7;
        else
            MLPConstants.shootPower = 0.5;

        turret.setAngle(targeting.getAngle());
        if (killed)
            shooter.setIdle(0);
        else if (state == State.intake)
            shooter.setIdle(MLPConstants.idleF);
        else {
            shooter.setTarget(targeting.getFlywheel());
            hood.setPos(targeting.getHood());
        }

        boolean ready = ready();
        if (ready && !wasReady)
            feedback.ready();
        wasReady = ready;
        feedback.setColor(killed ? Feedback.Color.RED : ready ? Feedback.Color.GREEN : state != State.intake ? Feedback.Color.BLUE : Feedback.Color.VIOLET);

        DataLog.put("flywheelActual", shooter.getVelocity());
        DataLog.put("state", killed ? -1 : state.ordinal());

        for (Subsystem subsystem : subsystems)
            subsystem.write();
    }

    public void debug(Telemetry telemetry) {
        telemetry.addLine("Bismillah");
        drive.debug(telemetry);
        targeting.debug(telemetry);
        shooter.debug(telemetry);
        turret.debug(telemetry);
    }
}
