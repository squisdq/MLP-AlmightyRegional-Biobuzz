package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.BallDetector;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DebugTool;

@TeleOp(group = "!1Tests")
public class BallDetectorTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        BallDetector detector = new BallDetector(hardwareMap);
        MultipleTelemetry multipleTelemetry = DebugTool.join(telemetry);

        waitForStart();
        while (opModeIsActive()) {
            detector.read();
            detector.debug(multipleTelemetry);
            multipleTelemetry.update();
        }
    }
}
