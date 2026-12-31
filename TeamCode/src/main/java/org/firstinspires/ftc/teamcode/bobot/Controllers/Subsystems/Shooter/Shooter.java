package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Control.EnhancedPowerController;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingEncoder;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingMotor;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingVoltageSensor;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DataLog;

@Config
public class Shooter implements Subsystem {
    public static double kP = 0.005, kS = 0.08, kV = 0.00038, threshold = 160, kSpinDown = 0.05, kHysteresis = 0.5, alpha = 0.6;
    public static double tolerance = 40, holdMs = 50, powerThreshold = 0.002;

    private final CachingMotor sMotor1, sMotor2;
    private final CachingEncoder sEncoder;
    private final CachingVoltageSensor battery;
    private final EnhancedPowerController controller;
    private double target, current, voltage;
    private boolean idle;
    private long inBandSince = -1;

    public Shooter(HardwareMap hMap) {
        sMotor1 = new CachingMotor(hMap, "sMotor1");
        sMotor1.setDirection(DcMotorSimple.Direction.REVERSE);
        sMotor1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        sMotor2 = new CachingMotor(hMap, "sMotor2");
        sMotor2.setDirection(DcMotorSimple.Direction.FORWARD);
        sMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        sEncoder = new CachingEncoder(sMotor1.get());
        sEncoder.setReversed(false);
        battery = new CachingVoltageSensor(hMap, "Control Hub");
        controller = new EnhancedPowerController(kP, kS, kV, threshold, kSpinDown, kHysteresis, alpha);
    }

    public void setTarget(double target) {
        idle = false;
        this.target = target;
    }

    public void setIdle(double target) {
        idle = true;
        this.target = target;
    }

    public boolean atTarget() {
//        return inBandSince >= 0 && System.nanoTime() - inBandSince >= holdMs * 1e6;
        return Math.abs(target - current) < 40;
    }

    public double getVelocity() {
        return current;
    }

    @Override
    public void read() {
        sEncoder.update();
        current = sEncoder.getVelocity();
        voltage = battery.getVoltage();
        DataLog.put("voltage", voltage);
        if (idle || Math.abs(target - current) > tolerance)
            inBandSince = -1;
        else if (inBandSince < 0)
            inBandSince = System.nanoTime();
    }

    @Override
    public void write() {
        DataLog.put("flywheelTarget", target);
        controller.set(kP, kS, kV, threshold, kSpinDown, kHysteresis, alpha);
        double power = idle ? controller.calculateIdle(current, target, voltage) : controller.calculate(current, target, voltage);
        sMotor1.setThreshold(powerThreshold);
        sMotor2.setThreshold(powerThreshold);
        sMotor1.set(power);
        sMotor2.set(power);
    }

    @Override
    public void debug(Telemetry telemetry) {
        telemetry.addLine("----- SHOOTER CONTROLLER -----");
        telemetry.addData("SC: AtTarget", atTarget());
        telemetry.addData("SC: Current", current);
        telemetry.addData("SC: Target", target);
        telemetry.addData("SC: Idle", idle);
        telemetry.addData("SC: State", controller.getState());
    }
}
