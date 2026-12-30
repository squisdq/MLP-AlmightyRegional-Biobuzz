package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.Intake;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DebugTool;

@Config
@TeleOp(group = "!1Tests")
public class IntakeTest extends OpMode {
    Intake iController;
    public static double iPower;

    MultipleTelemetry multipleTelemetry;

    @Override
    public void init() {
        iController = new Intake(hardwareMap);

        multipleTelemetry = DebugTool.join(telemetry);
    }

    @Override
    public void loop() {
        iController.setPower(iPower);

        iController.write();
        iController.debug(multipleTelemetry);
        multipleTelemetry.update();
    }
}
