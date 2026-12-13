package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.DropDownController;

@Config
@TeleOp(group = "!1Tests")
public class DropDownTest extends LinearOpMode {
    public static double pos = 0.5;

    @Override
    public void runOpMode(){
        DropDownController dController = new DropDownController(hardwareMap);
        MultipleTelemetry multipleTelemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        waitForStart();
        while(opModeIsActive()){
            if(gamepad1.a)
                dController.setUpPos();
            else if(gamepad1.b)
                dController.setDownPos();
            else
                dController.setPos(pos);

            dController.update();
            multipleTelemetry.addData("pos", pos);
            multipleTelemetry.update();
        }
    }
}