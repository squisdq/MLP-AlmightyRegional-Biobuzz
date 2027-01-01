package org.firstinspires.ftc.teamcode.bobot.Utilities.Base;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DataLog;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor.PetrichorCore;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.DebugTool;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Log.Profiler;

import java.util.List;

public abstract class LinearOpModeWrapper extends LinearOpMode {
    private List<LynxModule> hubs;

    protected void setup() {
        Profiler.reset();
        hubs = hardwareMap.getAll(LynxModule.class);
        for (LynxModule hub : hubs) hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);
        telemetry = DebugTool.join(telemetry);
    }

    protected boolean active() {
        telemetry.update();
        Profiler.loop();
        DataLog.next();
        if (!PetrichorCore.on())
            for (LynxModule hub : hubs) hub.clearBulkCache();
        return opModeIsActive();
    }
}
