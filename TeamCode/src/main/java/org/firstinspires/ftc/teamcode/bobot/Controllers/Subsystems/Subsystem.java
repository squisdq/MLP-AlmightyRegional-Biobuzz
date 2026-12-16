package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public interface Subsystem {
    void update();

    default void debug(Telemetry telemetry){}
}
