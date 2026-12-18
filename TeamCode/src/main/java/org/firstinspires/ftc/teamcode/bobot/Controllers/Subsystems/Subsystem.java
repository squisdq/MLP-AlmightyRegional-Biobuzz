package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public interface Subsystem {
    default void read() {}
    void write();
    default void debug(Telemetry telemetry) {}
}
