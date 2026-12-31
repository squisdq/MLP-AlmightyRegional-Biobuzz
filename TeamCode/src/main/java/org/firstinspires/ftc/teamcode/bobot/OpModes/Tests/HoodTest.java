package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.Hood;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.ShotTable;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DebugTool;

@Config
@TeleOp(group = "!1Tests")
public class HoodTest extends LinearOpMode {
    public static double pos = 0.5;
    public static double dx = 40, dy = 20;
    public static boolean useDistance = false;

    @Override
    public void runOpMode(){
        Hood hController = new Hood(hardwareMap);
        MultipleTelemetry multipleTelemetry = DebugTool.join(telemetry);

        waitForStart();
        while(opModeIsActive()){
            if(useDistance)
                hController.setPos(ShotTable.hood.get(dx, dy));
            else
                hController.setPos(pos);

            hController.write();
            hController.debug(multipleTelemetry);
            multipleTelemetry.update();
        }
    }
}
