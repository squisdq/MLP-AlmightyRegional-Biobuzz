package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Hood;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.ShotTable;

@Config
@TeleOp(group = "!1Tests")
public class HoodTest extends LinearOpMode {
    public static double pos = 0.5;
    public static double distance = 50;
    public static boolean useDistance = false;

    @Override
    public void runOpMode(){
        Hood hController = new Hood(hardwareMap);
        MultipleTelemetry multipleTelemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        waitForStart();
        while(opModeIsActive()){
            if(useDistance)
                hController.setPos(ShotTable.hood.get(distance));
            else
                hController.setPos(pos);

            hController.write();
            hController.debug(multipleTelemetry);
            multipleTelemetry.update();
        }
    }
}
