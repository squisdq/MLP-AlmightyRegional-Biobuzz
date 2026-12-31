package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.ServoSubsystem;

@Config
public class PushBack extends ServoSubsystem {
    public static double upPos = 0.38, flowerPos = 0.68;

    public PushBack(HardwareMap hMap) {
        super(hMap, "pushServo", upPos, 600, 2400);
    }

    public void setUpPos() {
        pos = upPos;
    }

    public void setFlowerPos() {
        pos = flowerPos;
    }

    public void toggle() {
        pos = pos == upPos ? flowerPos : upPos;
    }
}
