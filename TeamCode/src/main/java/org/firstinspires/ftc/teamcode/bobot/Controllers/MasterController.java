package org.firstinspires.ftc.teamcode.bobot.Controllers;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.ShooterStateMachine;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TurretAimer;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ShootingMechanisms.BlockerController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ShootingMechanisms.HoodController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ShootingMechanisms.ShooterController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ShootingMechanisms.TurretController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ToolMechanisms.IndicatorController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ToolMechanisms.IntakeController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ToolMechanisms.PushBackController;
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
    private final TurretController tController;
    private final HoodController hController;
    private final IndicatorController lgbtController;
    private final Follower follower;
    private final List<LynxModule> hubs;

    private final TurretAimer aimer;
    private final ShooterStateMachine shot;

    private final ElapsedTime loopTimer = new ElapsedTime();

    private boolean slowMode, armUp;
    private double loopTime;

    public MasterController(HardwareMap hMap, Follower follower){
        iController = new IntakeController(hMap);
        sController = new ShooterController(hMap);
        bController = new BlockerController(hMap);
        pController = new PushBackController(hMap);
        tController = new TurretController(hMap);
        hController = new HoodController(hMap);
        lgbtController = new IndicatorController(hMap);
        this.follower = follower;

        hubs = hMap.getAll(LynxModule.class);
        for(LynxModule hub : hubs)
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        aimer = new TurretAimer(follower);
        shot = new ShooterStateMachine(sController, hController, iController, bController);

        setTMode(tModes.gCentric);
        lgbtController.setColor(IndicatorController.Color.AZURE);
    }

    public void initServo(){
        pController.update();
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
        iController.intake(1);
    }

    public void outtake(){
        iController.intake(-0.4);
    }

    public void stopIntake(){
        iController.intake(0);
        shot.afterShoot();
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
        shot.shoot();
    }

    public void afterShoot(){
        shot.afterShoot();
    }

    public void setShooter(boolean isOn){
        shot.setShooter(isOn);
    }

    public void toggleShooter(){
        shot.toggleShooter();
    }

    public void killShooter(){
        shot.kill();
    }

    public boolean getSOn(){
        return shot.isOn();
    }

    public boolean atTarget(){
        return shot.atTarget();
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
        shot.setManual();
    }

    public void toggleManual(){
        shot.toggleManual(aimer.getMode());
    }

    public void setTMode(tModes tMode){
        aimer.setMode(tMode);
        shot.onAimModeChanged(tMode);
    }

    public void sweepTMode(){
        aimer.sweepMode();
        shot.onAimModeChanged(aimer.getMode());
    }

    public void toggleSWM(){
        aimer.toggleSWM();
    }

    public void setSWM(boolean on){
        aimer.setSWM(on);
    }

    public void sweepGoal(){
        aimer.sweepGoal();
    }

    public void sweepAim(){
        aimer.sweepAim();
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

        lgbtController.setColor(shot.indicatorColor());

        aimer.update();
        shot.updateTargets(aimer);
        tController.setAngle(aimer.getAngle());

        iController.update();
        tController.update();
        sController.update();
        bController.update();
        pController.update();
    }

    public void debug(MultipleTelemetry telemetry){
        telemetry.addLine("Bismillah");
        telemetry.addData("x", follower.pose().x());
        telemetry.addData("y", follower.pose().y());
        telemetry.addData("heading", follower.pose().heading());
        telemetry.addData("loopTime", loopTime);
        telemetry.addData("loopHz", 1000 / loopTime);
        telemetry.addData("distance", aimer.getDistance());
        telemetry.addData("dx", TurretMath.dX(follower));
        telemetry.addData("dy", TurretMath.dY(follower));
        sController.debug(telemetry);
//        hController.debug(telemetry);
//        shot.debug(telemetry);
    }

    public enum tModes{
        gCentric, fCentric, rCentric, pCentric
    }

    public enum sModes{
        lut, fixed, manual
    }
}
