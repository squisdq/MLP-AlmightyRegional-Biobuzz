package org.firstinspires.ftc.teamcode.bobot.OpModes.Tests;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@Config
@TeleOp(group = "!1Tests")
public class HardwareTest extends LinearOpMode {
    public static double power = 0.3, testMs = 400, minCurrent = 0.15, minTicks = 20;

    @Override
    public void runOpMode() {
        telemetry.addLine("Поставь робота на подставку: все моторы по очереди покрутятся");
        telemetry.update();
        waitForStart();

        StringBuilder report = new StringBuilder();
        for (DcMotorEx motor : hardwareMap.getAll(DcMotorEx.class)) {
            if (!opModeIsActive())
                return;
            String name = hardwareMap.getNamesOf(motor).iterator().next();
            DcMotor.RunMode mode = motor.getMode();
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            int start = motor.getCurrentPosition();
            double current = 0;
            int samples = 0, ticks = 0;
            for (int dir = 1; dir >= -1; dir -= 2) {
                motor.setPower(power * dir);
                long end = System.currentTimeMillis() + (long) testMs;
                while (System.currentTimeMillis() < end && opModeIsActive()) {
                    current += motor.getCurrent(CurrentUnit.AMPS);
                    samples++;
                    ticks = Math.max(ticks, Math.abs(motor.getCurrentPosition() - start));
                }
            }
            motor.setPower(0);
            motor.setMode(mode);
            current /= Math.max(samples, 1);
            report.append(String.format("%s  %.2f A  %d ticks  %s\n", name, current, ticks,
                    current < minCurrent ? "FAIL нет тока" : ticks < minTicks ? "WARN энкодер не считает" : "PASS"));
            telemetry.addLine(report.toString());
            telemetry.update();
        }

        while (opModeIsActive()) {
            telemetry.addLine(report.toString());
            telemetry.update();
        }
    }
}
