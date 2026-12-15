package org.firstinspires.ftc.teamcode.bobot.Controllers;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.onInterrupt;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.ShooterStateHandler;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem.tModes;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.BlockerController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.HoodController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.ShooterController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.TurretController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.DropDownController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.IndicatorController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.IntakeController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.PushBackController;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.PoseStorage;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.MLPGamepad;

import java.util.Arrays;
import java.util.List;

public class MasterController {
    public final IntakeController iController;
    public final ShooterController sController;
    public final BlockerController bController;
    public final PushBackController pController;
    public final DropDownController dController;
    public final TurretController tController;
    public final HoodController hController;
    public final IndicatorController lgbtController;
    public final TargetingSystem tSystem;
    public final ShooterStateHandler stateHandler;

    private final Follower follower;
    private final List<Subsystem> subsystems;

    private boolean slowMode, armUp = true, shooting;

    public MasterController(HardwareMap hMap, Follower follower){
        iController = new IntakeController(hMap);
        sController = new ShooterController(hMap);
        bController = new BlockerController(hMap);
        pController = new PushBackController(hMap);
        dController = new DropDownController(hMap);
        tController = new TurretController(hMap);
        hController = new HoodController(hMap);
        lgbtController = new IndicatorController(hMap);
        this.follower = follower;

        subsystems = Arrays.asList(iController, sController, bController, pController, dController, tController, hController, lgbtController);

        tSystem = new TargetingSystem(follower);
        stateHandler = new ShooterStateHandler(sController, hController);

        setTMode(tModes.gCentric);
        lgbtController.setColor(IndicatorController.Color.AZURE);
    }

    public void initServo(){
        pController.update();
        dController.update();
        bController.update();
        lgbtController.update();
    }

    public void intake(){
        if(!shooting)
            iController.intake(1);
    }

    public void outtake(){
        if(!shooting)
            iController.intake(-0.4);
    }

    public void stopIntake(){
        iController.intake(0);
    }

    public boolean isShooting(){
        return shooting;
    }

    public Command shoot(){
        return race(
                sequential(
                        waitUntil(stateHandler::isOn),
                        instant(() -> {
                            shooting = true;
                            iController.intake(0);
                        }),
                        bController.open(),
                        infinite(() -> iController.intake(MLPConstants.shootPower))
                ),
                onInterrupt(this::afterShoot)
        ).requiring(iController, bController);
    }

    public void afterShoot(){
        shooting = false;
        iController.intake(0);
        bController.setBlockPos();
    }

    public void toggleArm(){
        armUp = !armUp;

        if(armUp)
            pController.setUpPos();
        else
            pController.setFlowerPos();
    }

    public void setArmUp(){
        armUp = true;
        pController.setUpPos();
    }

    public void setArmFlower(){
        armUp = false;
        pController.setFlowerPos();
    }

    public void setShooter(boolean isOn){
        stateHandler.setShooter(isOn);
    }

    public void toggleShooter(){
        stateHandler.toggleShooter();
    }

    public void killShooter(){
        stateHandler.kill();
    }

    public boolean getSOn(){
        return stateHandler.isOn();
    }

    public boolean atTarget(){
        return stateHandler.atTarget();
    }

    public void setSPower(double sPower){
        MLPConstants.shootPower = sPower;
    }

    public void setFixF(double fixF){
        MLPConstants.fixF = fixF;
    }

    public void setFixH(double fixHood){
        MLPConstants.fixHood = fixHood;
    }

    public void setManual(){
        stateHandler.setManual();
    }

    public void toggleManual(){
        stateHandler.toggleManual(tSystem.getMode());
    }

    public void setTMode(tModes tMode){
        tSystem.setMode(tMode);
        stateHandler.onAimModeChanged(tMode);
    }

    public void sweepTMode(){
        tSystem.sweepMode();
        stateHandler.onAimModeChanged(tSystem.getMode());
    }

    public void toggleSWM(){
        tSystem.toggleSWM();
    }

    public void setSWM(boolean on){
        tSystem.setSWM(on);
    }

    public void sweepGoal(){
        tSystem.sweepGoal();
    }

    public void sweepAim(){
        tSystem.sweepAim();
    }

    public void resetPositionRight(){
        follower.setPose(PoseStorage.rightResetPose);
    }

    public void resetPositionLeft(){
        follower.setPose(PoseStorage.leftResetPose);
    }

    public void sweepSlowMode(){
        slowMode = !slowMode;
    }

    public void drive(boolean fieldCentric, MLPGamepad pad, boolean slow){
        applyDrive(fieldCentric, pad, slow ? MLPConstants.slowModeK : 1);
    }

    public void drive(boolean fieldCentric, MLPGamepad pad){
        applyDrive(fieldCentric, pad, pad.rightTrigger.down ? MLPConstants.slowModeK : 1);
    }

    public void driveAnalog(boolean fieldCentric, MLPGamepad pad){
        applyDrive(fieldCentric, pad, 1 - (1 - MLPConstants.slowModeK) * pad.gamepad.right_trigger);
    }

    private void applyDrive(boolean fieldCentric, MLPGamepad pad, double k){
        double forward = -pad.leftY * k;
        double strafe = -pad.leftX * k;
        double turn = -pad.rightX * k * MLPConstants.turnK;

        if(fieldCentric)
            follower.manual(ManualDrive.fieldCentric(forward, strafe, turn, follower.pose().heading()));
        else
            follower.manual(forward, strafe, turn);
    }

    public void update(){
        if(iController.getPower() != 0 || shooting)
            dController.setDownPos();
        else
            dController.setUpPos();

        lgbtController.setColor(stateHandler.indicatorColor());

        tSystem.update();
        stateHandler.updateTargets(tSystem);
        tController.setAngle(tSystem.getAngle());

        for(Subsystem subsystem : subsystems)
            subsystem.update();
    }

    public void debug(Telemetry telemetry){
        telemetry.addLine("Bismillah");
        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());
        tSystem.debug(telemetry);
        sController.debug(telemetry);
    }
}
