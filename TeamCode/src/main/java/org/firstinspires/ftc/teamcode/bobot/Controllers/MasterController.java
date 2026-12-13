package org.firstinspires.ftc.teamcode.bobot.Controllers;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.ShooterStateHandler;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem.tModes;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.BlockerController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.HoodController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.ShooterController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.TurretController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.DropDownController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.IndicatorController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.IntakeController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.PushBackController;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.PoseStorage;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Input.MLPGamepad;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.TurretMath;

import java.util.List;


public class MasterController {
    private final IntakeController iController;
    private final ShooterController sController;
    private final BlockerController bController;
    private final PushBackController pController;
    private final DropDownController dController;
    private final TurretController tController;
    private final HoodController hController;
    private final IndicatorController lgbtController;
    private final Follower follower;
    private final List<LynxModule> hubs;

    private final TargetingSystem tSystem;
    private final ShooterStateHandler stateHandler;

    private final ElapsedTime loopTimer = new ElapsedTime();

    private boolean slowMode, armUp = true;
    private double loopTime;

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

        hubs = hMap.getAll(LynxModule.class);
        for(LynxModule hub : hubs)
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        tSystem = new TargetingSystem(follower);
        stateHandler = new ShooterStateHandler(sController, hController, iController, bController);

        setTMode(tModes.gCentric);
        lgbtController.setColor(IndicatorController.Color.AZURE);
    }

    public void initServo(){
        pController.update();
        dController.update();
        bController.update();
    }

    public void initTurret(){
        tController.update();
    }

    public void resetPP(HardwareMap hMap){
        GoBildaPinpointDriver odo = hMap.get(GoBildaPinpointDriver.class, "odo");
        odo.resetPosAndIMU();
        odo.resetDeviceConfigurationForOpMode();
    }

    public void intake(){
        if(!stateHandler.isShooting())
            iController.intake(1);
    }

    public void outtake(){
        if(!stateHandler.isShooting())
            iController.intake(-0.4);
    }

    public void stopIntake(){
        iController.intake(0);
        stateHandler.afterShoot();
    }

    public void toggleArm(){
        armUp = !armUp;

        if(armUp)
            pController.setUpPos();
        else
            pController.setFlowerPos();
    }

    public void setArmUp(){
        pController.setUpPos();
    }

    public void setArmFlower(){
        pController.setFlowerPos();
    }


    public void shoot(){
        stateHandler.shoot();
    }

    public void afterShoot(){
        stateHandler.afterShoot();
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
        loopTime = loopTimer.milliseconds();
        loopTimer.reset();

        for(LynxModule hub : hubs)
            hub.clearBulkCache();

        if(iController.getPower() != 0 || stateHandler.isShooting())
            dController.setDownPos();
        else
            dController.setUpPos();

        lgbtController.setColor(stateHandler.indicatorColor());

        tSystem.update();
        stateHandler.updateTargets(tSystem);
        tController.setAngle(tSystem.getAngle());

        iController.update();
        tController.update();
        sController.update();
        bController.update();
        pController.update();
        dController.update();
    }

    public void debug(MultipleTelemetry telemetry){
        telemetry.addLine("Bismillah");
        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());
        telemetry.addData("loopTime", loopTime);
        telemetry.addData("loopHz", 1000 / loopTime);
        telemetry.addData("distance", tSystem.getDistance());
        telemetry.addData("dx", TurretMath.dX(follower));
        telemetry.addData("dy", TurretMath.dY(follower));
        sController.debug(telemetry);
//        hController.debug(telemetry);
//        shot.debug(telemetry);
    }

}
