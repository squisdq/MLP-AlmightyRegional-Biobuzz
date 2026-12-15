package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

@Config
public class BlockerController implements Subsystem {
    public static double blockPos = 0.95, supplyPos = 0.83, moveMs = 300;

    private final CachingServo bServo;
    private double bPos = blockPos;

    public BlockerController(HardwareMap hMap){
        bServo = new CachingServo(hMap, "bServo");
        bServo.setDirection(Servo.Direction.FORWARD);
    }

    public void setBlockPos(){
        bPos = blockPos;
    }

    public void setSupplyPos(){
        bPos = supplyPos;
    }

    public void setPos(double pos){
        bPos = pos;
    }

    public Command open(){
        return sequential(instant(this::setSupplyPos), waitMs(moveMs));
    }

    public Command close(){
        return sequential(instant(this::setBlockPos), waitMs(moveMs));
    }

    @Override
    public void update(){
        bServo.set(bPos);
    }

    @Override
    public void debug(Telemetry telemetry){
        telemetry.addData("BC: Pos", bPos);
    }
}
