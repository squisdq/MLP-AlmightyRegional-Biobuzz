package org.firstinspires.ftc.teamcode.bobot.OpModes.Auto;

import com.pedropathing.api.Paths;
import static com.pedropathing.ivy.commands.Commands.*;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.teamcode.bobot.Utilities.AutoRoutines.FollowCommands.safeAndSlow;
import static org.firstinspires.ftc.teamcode.bobot.Utilities.AutoRoutines.FollowCommands.safeFollow;
import static org.firstinspires.ftc.teamcode.bobot.Utilities.AutoRoutines.FollowCommands.slowFollow;

import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.bobot.Controllers.MasterController;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Base.LinearOpModeWrapper;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.PoseStorage;
import org.firstinspires.ftc.teamcode.bobot.Utilities.AutoRoutines.AutoCommands;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "SANA", group = "!0Auto")
public class SanaAuto extends LinearOpModeWrapper {

    private final double intakeMS = 1800, shootMS = 1000;
    private Follower follower;
    private AutoCommands commands;
    private MasterController masterController;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(58.9254, 133.1108, -90);
    private final Pose toGarden = poseFactory.of(8.9832, 8.6669, 0);

    private final Pose toGardenControl1 = poseFactory.of(58.8328, 70.642, 0);
    private final Pose toGardenControl2 = poseFactory.of(84.848, 2.4044, 0);
    private final Pose toGardenSegment2Start = poseFactory.of(8.9832, 8.6669, -86.0552);
    private final Pose toGardenSegment2End = poseFactory.of(8.9832, 8.6669, 0);
    private final Pose toGardenSegment3Heading = poseFactory.of(8.9832, 8.6669, 0);


    public Command autoRoutine() {
        return sequential(
                commands.shooter(true),
                waitMs(6000),
                commands.shoot(shootMS),
                commands.intake(),
                commands.shooter(false),
                safeAndSlow(follower, toGarden(), 0.43),
                stopOpMode()
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        setup();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        masterController = new MasterController(hardwareMap, follower);
        masterController.initServo();
        commands = new AutoCommands(masterController);

        waitForStart();
        schedule(autoRoutine());

        while (active()) {
            follower.update();
            Scheduler.execute();
            masterController.update();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }
        }
        PoseStorage.startPose = follower.pose();
    }

    public Path toGarden() {
        return Paths.curve(start, toGardenControl1, toGardenControl2, toGarden).linear(-90, 0);
    }

    private Command stopOpMode(){return instant(this::requestOpModeStop);}
}
