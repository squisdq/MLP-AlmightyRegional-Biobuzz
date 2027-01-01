package org.firstinspires.ftc.teamcode.bobot.Controllers.Logic;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Robot;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;

public class AutoCommands {
    private final Robot robot;

    public AutoCommands(Robot robot) {
        this.robot = robot;
        robot.states.keepUp();
    }

    public Command intake() {
        return instant(() -> robot.setIntake(1));
    }

    public Command outtake() {
        return instant(() -> robot.setIntake(-MLPConstants.outtakePower));
    }

    public Command stopIntake() {
        return instant(() -> robot.setIntake(0));
    }

    public Command armUp() {
        return instant(robot.pushBack::setUpPos);
    }

    public Command armFlower() {
        return instant(robot.pushBack::setFlowerPos);
    }

    public Command shooter(boolean on) {
        return instant(() -> robot.setShooter(on));
    }

    public Command shoot(double ms) {
        return sequential(
                shooter(true),
                waitUntil(robot::atTarget),
                race(robot.shoot(), waitMs(ms))
        );
    }
}
