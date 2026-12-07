package org.firstinspires.ftc.teamcode.bobot.Controllers.ShootingMechanisms;

import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingEncoder;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingMotor;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingVoltageSensor;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Math.MLPLut;
import org.firstinspires.ftc.teamcode.bobot.Utilities.PowerControllers.EnhancedPowerController;

@Config
public class ShooterController {
    private final CachingMotor sMotor1, sMotor2;
    private final CachingEncoder sEncoder1, sEncoder2;
    private static String hubId = "Control Hub";

    private EnhancedPowerController controller;
    private CachingVoltageSensor battery;

    private MLPLut sLut;

    public static double kP = 0.005, kS = 0.13, kV = 0.00038, threshold = 160, coastThreshold = 50, kHysteresis = 0.5, alpha = 1.00;
    public static boolean coastEnabled = true;

    private double target = 0, current = 0;
    private boolean idle;

    public ShooterController(HardwareMap hMap){
        sMotor1 = new CachingMotor(hMap, "sMotor1");
        sMotor1.setDirection(DcMotorSimple.Direction.REVERSE);
        sMotor1.get().setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        sMotor2 = new CachingMotor(hMap, "sMotor2");
        sMotor2.setDirection(DcMotorSimple.Direction.FORWARD);
        sMotor2.get().setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        sEncoder1 = new CachingEncoder(sMotor1.get());
        sEncoder2 = new CachingEncoder(sMotor2.get());

        battery = new CachingVoltageSensor(hMap, hubId);
        controller = new EnhancedPowerController(kP, kS, kV, threshold, coastThreshold, kHysteresis, alpha);

        sLut = MLPLut.builder()
                .add(27, 1260)
                .add(33, 1280)
                .add(50, 1340)
                .add(56, 1360)
                .add(62, 1380)
                .add(69, 1410)
                .allowExtrapolation(true)
                .build();
    }

    public boolean atTarget(){
        return (Math.abs(target - current) <= 40);
    }

    public void setTarget(double fTarget){
        idle = false;
        this.target = fTarget;
    }

    public void setIdle(double idleTarget){
        idle = true;
        this.target = idleTarget;
    }

    public double getSLut(double distance){
        return sLut.get(distance);
    }

    public EnhancedPowerController.State getState(){
        return controller.getState();
    }

    public void update(){
        sEncoder2.update();

        current = -sEncoder2.getVelocity();

        double voltage = battery.getVoltage();
        double power;

        if(target == 0)
            power = 0;
        else if(idle)
            power = current > target + coastThreshold ? 0 : (kS + kV * target) * 12.0 / voltage;
        else{
            controller.set(kP, kS, kV, threshold, coastThreshold, kHysteresis, alpha);
            controller.setCoastEnabled(coastEnabled);
            power = controller.calculate(current, target, voltage);
        }

        sMotor1.set(power);
        sMotor2.set(power);
    }

    public void debug(MultipleTelemetry telemetry){
        telemetry.addLine("----- SHOOTER CONTROLLER -----");
        telemetry.addData("SC: AtTarget", atTarget());
        telemetry.addData("SC: Current", current);
        telemetry.addData("SC: Target", target);
        telemetry.addData("SC: Idle", idle);
        telemetry.addData("SC: State", controller.getState());
    }
}