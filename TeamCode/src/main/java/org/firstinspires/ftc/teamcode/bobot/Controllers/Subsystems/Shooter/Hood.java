package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Shooter;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.ServoSubsystem;

@Config
public class Hood extends ServoSubsystem {
    public static double minPos = 0.5, maxPos = 0.65;

    public Hood(HardwareMap hMap) {
        super(hMap, "hServo", minPos, 600, 2400);
    }

    @Override
    public void setPos(double pos) {
        this.pos = Range.clip(pos, minPos, maxPos);
    }
}
