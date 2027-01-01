package org.firstinspires.ftc.teamcode.bobot.Utilities.Base;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Robot;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.PoseStorage;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DataLog;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.Profiler;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.BindMapConsumer;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.MLPGamepad;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor.PetrichorCore;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DebugTool;

import java.util.List;

@Config
public abstract class OpModeWrapper extends LinearOpMode {
    public static boolean profile = true;
    public static double telemetryMs = 50;

    protected final BindMapConsumer binds = new BindMapConsumer();
    protected Follower follower;
    protected Robot robot;
    protected MLPGamepad pad1, pad2;

    private final ElapsedTime telemetryTimer = new ElapsedTime();
    private List<LynxModule> hubs;

    protected abstract void setup();

    protected void run() {}

    protected void debug() {}

    public void schedule(Command... commands) {
        Scheduler.schedule(commands);
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        Profiler.reset();
        hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        telemetry = DebugTool.join(telemetry);
        telemetry.setMsTransmissionInterval(200);
        telemetry.setDisplayFormat(Telemetry.DisplayFormat.MONOSPACE);

        follower = Constants.create(hardwareMap);
        robot = new Robot(hardwareMap, follower);
        robot.initServo();
        robot.feedback.setGamepads(gamepad1, gamepad2);
        follower.setPose(PoseStorage.startPose);
        follower.update();

        pad1 = new MLPGamepad(gamepad1);
        pad2 = new MLPGamepad(gamepad2);
        setup();

        waitForStart();
        while (opModeIsActive()) {
            update();
            if (PetrichorCore.on())
                sleep(1);
        }
        Scheduler.reset();
    }

    private void update() {
        Profiler.mark("sdk");
        Profiler.loop();
        if (!PetrichorCore.on())
            for (LynxModule hub : hubs) hub.clearBulkCache();

        follower.update();
        Profiler.mark("follower");

        pad1.update();
        pad2.update();
        binds.update();
        run();
        Profiler.mark("input");

        Scheduler.execute();
        Profiler.mark("commands");

        robot.update();
        Profiler.mark("subsystems");

        if (PetrichorCore.on()) {
            DataLog.put("petrichorHz", PetrichorCore.hz);
            DataLog.put("petrichorRead", PetrichorCore.readMs);
            DataLog.put("petrichorWrite", PetrichorCore.writeMs);
        }
        if (telemetryTimer.milliseconds() > telemetryMs) {
            telemetryTimer.reset();
            if (PetrichorCore.on())
                telemetry.addData("petrichor", "%.0f Hz  read %.1f  write %.1f ms  %s",
                        PetrichorCore.hz, PetrichorCore.readMs, PetrichorCore.writeMs, PetrichorCore.error);
            if (profile)
                Profiler.print(telemetry);
            robot.debug(telemetry);
            debug();
            telemetry.update();
        }
        Profiler.mark("telemetry");
        DataLog.next();
    }
}
