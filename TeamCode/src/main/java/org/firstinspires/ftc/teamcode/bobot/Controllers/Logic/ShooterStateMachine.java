package org.firstinspires.ftc.teamcode.bobot.Controllers.Logic;

import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.bobot.Controllers.MasterController.sModes;
import org.firstinspires.ftc.teamcode.bobot.Controllers.MasterController.tModes;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ShootingMechanisms.BlockerController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ShootingMechanisms.HoodController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ShootingMechanisms.ShooterController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ToolMechanisms.IndicatorController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.ToolMechanisms.IntakeController;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;

public class ShooterStateMachine {
    public enum PowerState { OFF, ON, KILLED }
    public enum FeedState { IDLE, OPENING, FEEDING }

    private final ShooterController shooter;
    private final HoodController hood;
    private final IntakeController intake;
    private final BlockerController blocker;
    private final ElapsedTime feedTimer = new ElapsedTime();

    private PowerState power = PowerState.OFF;
    private FeedState feed = FeedState.IDLE;
    private sModes sMode = sModes.fixed;

    public ShooterStateMachine(ShooterController shooter, HoodController hood,
                               IntakeController intake, BlockerController blocker) {
        this.shooter = shooter;
        this.hood = hood;
        this.intake = intake;
        this.blocker = blocker;
    }

    public void setShooter(boolean on) {
        if (on)
            power = PowerState.ON;
        else if (power == PowerState.ON)
            power = PowerState.OFF;
    }

    public void toggleShooter() {
        setShooter(!isOn());
    }

    public void kill() {
        power = PowerState.KILLED;
    }

    public boolean isOn() {
        return power == PowerState.ON;
    }

    public boolean isKilled() {
        return power == PowerState.KILLED;
    }

    public PowerState getPowerState() {
        return power;
    }

    public boolean atTarget() {
        return shooter.atTarget();
    }

    public void shoot() {
        if (!isOn()) {
            if (feed != FeedState.IDLE) {
                intake.intake(0);
                afterShoot();
            }
            return;
        }

        switch (feed) {
            case IDLE:
                intake.intake(0);
                blocker.setSupplyPos();
                feedTimer.reset();
                feed = FeedState.OPENING;
                break;
            case OPENING:
                if (feedTimer.milliseconds() < MLPConstants.shootDelay)
                    break;
                feed = FeedState.FEEDING;
            case FEEDING:
                intake.intake(MLPConstants.shootPower);
                break;
        }
    }

    public void afterShoot() {
        feed = FeedState.IDLE;
        blocker.setBlockPos();
    }

    public boolean isShooting() {
        return feed != FeedState.IDLE;
    }

    public FeedState getFeedState() {
        return feed;
    }

    public void onAimModeChanged(tModes tMode) {
        if (sMode != sModes.manual)
            sMode = tMode == tModes.gCentric || tMode == tModes.pCentric ? sModes.lut : sModes.fixed;
    }

    public void setManual() {
        sMode = sModes.manual;
    }

    public void toggleManual(tModes currentAimMode) {
        sMode = sMode == sModes.manual ? sModes.fixed : sModes.manual;
        onAimModeChanged(currentAimMode);
    }

    public sModes getSMode() {
        return sMode;
    }

    public void updateTargets(TurretAimer aimer) {
        if (!isOn()) {
            shooter.setIdle(isKilled() ? 0 : MLPConstants.idleF);
            return;
        }

        double fTarget = MLPConstants.fixF;

        if (sMode == sModes.lut) {
            double lutDistance = aimer.getLutDistance();
            fTarget = shooter.getSLut(lutDistance);
            hood.setDistance(lutDistance);
        } else
            hood.setPos(MLPConstants.fixHood);

        shooter.setTarget(fTarget);
    }

    public IndicatorController.Color indicatorColor() {
        switch (power) {
            case KILLED: return IndicatorController.Color.BLUE;
            case ON:     return shooter.atTarget() ? IndicatorController.Color.GREEN : IndicatorController.Color.RED;
            default:     return IndicatorController.Color.ORANGE;
        }
    }

    public void debug(MultipleTelemetry telemetry) {
        telemetry.addData("SSM: power", power);
        telemetry.addData("SSM: feed", feed);
        telemetry.addData("SSM: sMode", sMode);
    }
}
