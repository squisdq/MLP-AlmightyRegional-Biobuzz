package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.ServoSubsystem;

@Config
public class DropDown extends ServoSubsystem {
    public static double upPos = 0.33, midPos = 0.48, downPos = 0.5;

    public DropDown(HardwareMap hMap) {
        super(hMap, "dropServo", upPos, 500, 2500);
    }

    public void setUpPos() {
        pos = upPos;
    }

    public void setDownPos() {
        pos = downPos;
    }

    public void setMidPos() {
        pos = midPos;
    }
}
