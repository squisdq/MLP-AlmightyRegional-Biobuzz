package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.ShooterStateHandler;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.BlockerController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.HoodController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.ShooterController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.DropDownController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.IndicatorController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.IntakeController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.PushBackController;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.MLPGamepad;

import java.util.List;

@Config
@TeleOp(group = "!1Tests", name = "ToolTest")
public class ToolTest extends OpMode {
    public static double speed = 1800, angle = 0.27;

    private IntakeController iController;
    private ShooterController sController;
    private BlockerController bController;
    private PushBackController pController;
    private DropDownController dController;
    private HoodController hController;
    private IndicatorController lgbtController;
    private ShooterStateHandler stateHandler;
    private List<LynxModule> hubs;
    private MultipleTelemetry multipleTelemetry;
    private MLPGamepad pad;

    @Override
    public void init() {
        iController = new IntakeController(hardwareMap);
        sController = new ShooterController(hardwareMap);
        bController = new BlockerController(hardwareMap);
        pController = new PushBackController(hardwareMap);
        dController = new DropDownController(hardwareMap);
        hController = new HoodController(hardwareMap);
        lgbtController = new IndicatorController(hardwareMap);

        hubs = hardwareMap.getAll(LynxModule.class);
        for(LynxModule hub : hubs)
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        stateHandler = new ShooterStateHandler(sController, hController, iController, bController);
        stateHandler.setManual();

        pController.update();
        dController.update();
        bController.update();

        pad = new MLPGamepad(gamepad1);
        multipleTelemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }

    @Override
    public void loop() {
        for(LynxModule hub : hubs)
            hub.clearBulkCache();

        pad.update();

        if(pad.leftTrigger.down)
            iController.intake(1);
        else if(pad.leftBumper.down)
            iController.intake(-0.4);
        else if(pad.rightTrigger.down)
            stateHandler.shoot();
        else {
            iController.intake(0);
            stateHandler.afterShoot();
        }

        if(pad.rightBumper.click)
            stateHandler.toggleShooter();
        if(pad.rightBumper.hold)
            stateHandler.kill();
        if(pad.y.rising)
            pController.setUpPos();
        if(pad.a.rising)
            pController.setFlowerPos();

        if(stateHandler.isOn())
            gamepad1.rumble(100);
        if(stateHandler.isOn() && stateHandler.atTarget())
            gamepad2.rumble(100);

        MLPConstants.fixF = speed;
        MLPConstants.fixHood = angle;

        if(iController.getPower() != 0 || stateHandler.isShooting())
            dController.setDownPos();
        else
            dController.setUpPos();

        lgbtController.setColor(stateHandler.indicatorColor());
        stateHandler.updateTargets(null);

        iController.update();
        sController.update();
        bController.update();
        pController.update();
        dController.update();

        sController.debug(multipleTelemetry);
        stateHandler.debug(multipleTelemetry);
        multipleTelemetry.update();
    }
}