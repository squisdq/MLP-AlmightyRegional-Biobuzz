package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingEncoder;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingMotor;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingVoltageSensor;
import org.firstinspires.ftc.teamcode.bobot.Utilities.PowerControllers.EnhancedPowerController;

@Config
public class ShooterController implements Subsystem {
    public static double kP = 0.005, kS = 0.13, kV = 0.00038, threshold = 160, coastThreshold = 50, kHysteresis = 0.5, alpha = 1.00;
    public static double tolerance = 40, holdMs = 50;
    public static boolean coastEnabled = true;

    private final CachingMotor sMotor1, sMotor2;
    private final CachingEncoder sEncoder2;
    private final CachingVoltageSensor battery;
    private final EnhancedPowerController controller;

    private double target, current;
    private boolean idle;
    private long inBandSince = -1;

    public ShooterController(HardwareMap hMap){
        sMotor1 = new CachingMotor(hMap, "sMotor1");
        sMotor1.setDirection(DcMotorSimple.Direction.REVERSE);
        sMotor1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        sMotor2 = new CachingMotor(hMap, "sMotor2");
        sMotor2.setDirection(DcMotorSimple.Direction.FORWARD);
        sMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        sEncoder2 = new CachingEncoder(sMotor2.get());
        battery = new CachingVoltageSensor(hMap, "Control Hub");
        controller = new EnhancedPowerController(kP, kS, kV, threshold, coastThreshold, kHysteresis, alpha);
    }

    public boolean atTarget(){
        return inBandSince >= 0 && System.nanoTime() - inBandSince >= holdMs * 1e6;
    }

    public void setTarget(double target){
        idle = false;
        this.target = target;
    }

    public void setIdle(double target){
        idle = true;
        this.target = target;
    }

    public EnhancedPowerController.State getState(){
        return controller.getState();
    }

    @Override
    public void update(){
        sEncoder2.update();
        current = -sEncoder2.getVelocity();

        if(Math.abs(target - current) > tolerance || idle)
            inBandSince = -1;
        else if(inBandSince < 0)
            inBandSince = System.nanoTime();

        controller.set(kP, kS, kV, threshold, coastThreshold, kHysteresis, alpha);
        controller.setCoastEnabled(coastEnabled);

        double power = idle
                ? controller.calculateIdle(current, target, battery.getVoltage())
                : controller.calculate(current, target, battery.getVoltage());

        sMotor1.set(power);
        sMotor2.set(power);
    }

    @Override
    public void debug(Telemetry telemetry){
        telemetry.addLine("----- SHOOTER CONTROLLER -----");
        telemetry.addData("SC: AtTarget", atTarget());
        telemetry.addData("SC: Current", current);
        telemetry.addData("SC: Target", target);
        telemetry.addData("SC: Idle", idle);
        telemetry.addData("SC: State", controller.getState());
    }
}
