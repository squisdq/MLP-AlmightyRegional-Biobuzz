package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.ServoSubsystem;

@Config
public class Blocker extends ServoSubsystem {
    public static double blockPos = 0.95, supplyPos = 0.83, moveMs = 300;

    public Blocker(HardwareMap hMap) {
        super(hMap, "bServo", blockPos, 600, 2400);
    }

    public void setBlockPos() {
        pos = blockPos;
    }

    public void setSupplyPos() {
        pos = supplyPos;
    }

    public Command open() {
        return sequential(instant(this::setSupplyPos), waitMs(moveMs));
    }

    public Command close() {
        return sequential(instant(this::setBlockPos), waitMs(moveMs));
    }
}
