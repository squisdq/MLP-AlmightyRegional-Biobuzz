package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Turret;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DebugTool;

@Config
@TeleOp(group = "!1Tests")
public class TurretTest extends OpMode {
    MultipleTelemetry multipleTelemetry;
    Turret tController;
    public static double tAngle = 0;

    @Override
    public void init() {
        tController = new Turret(hardwareMap);

        multipleTelemetry = DebugTool.join(telemetry);
    }

    @Override
    public void loop() {
        tController.setAngle(tAngle);
        tController.write();
        tController.debug(multipleTelemetry);
        multipleTelemetry.update();
    }
}
