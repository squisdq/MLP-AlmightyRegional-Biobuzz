package org.firstinspires.ftc.teamcode.bobot.Controllers.Logic;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Logic.TargetingSystem.tModes;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.HoodController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter.ShooterController;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools.IndicatorController;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.ShotTable;

public class ShooterStateHandler {
    public enum PowerState { OFF, ON, KILLED }
    public enum sModes { lut, fixed, manual }

    private final ShooterController shooter;
    private final HoodController hood;

    private PowerState power = PowerState.OFF;
    private sModes sMode = sModes.fixed;

    public ShooterStateHandler(ShooterController shooter, HoodController hood) {
        this.shooter = shooter;
        this.hood = hood;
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

    public void updateTargets(TargetingSystem aimer) {
        if (!isOn()) {
            shooter.setIdle(isKilled() ? 0 : MLPConstants.idleF);
            return;
        }

        if (sMode == sModes.lut) {
            double distance = aimer.getLutDistance();
            shooter.setTarget(ShotTable.flywheel.get(distance));
            hood.setPos(ShotTable.hood.get(distance));
        } else {
            shooter.setTarget(MLPConstants.fixF);
            hood.setPos(MLPConstants.fixHood);
        }
    }

    public IndicatorController.Color indicatorColor() {
        switch (power) {
            case KILLED: return IndicatorController.Color.BLUE;
            case ON:     return shooter.atTarget() ? IndicatorController.Color.GREEN : IndicatorController.Color.RED;
            default:     return IndicatorController.Color.ORANGE;
        }
    }

    public void debug(Telemetry telemetry) {
        telemetry.addData("SSM: power", power);
        telemetry.addData("SSM: sMode", sMode);
    }
}
