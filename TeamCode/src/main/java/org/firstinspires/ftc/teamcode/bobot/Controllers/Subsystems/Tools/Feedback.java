package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

@Config
public class Feedback implements Subsystem {
    public enum Color {
        OFF(0, 0, 0, 0), RED(0.277, 1, 0, 0), ORANGE(0.333, 1, 0.4, 0), YELLOW(0.388, 1, 1, 0),
        GREEN(0.5, 0, 1, 0), AZURE(0.555, 0, 0.6, 1), BLUE(0.611, 0, 0, 1), VIOLET(0.722, 0.6, 0, 1), WHITE(1, 1, 1, 1);

        final double pos, r, g, b;

        Color(double pos, double r, double g, double b) {
            this.pos = pos;
            this.r = r;
            this.g = g;
            this.b = b;
        }
    }

    public static double flashMs = 900, blinkMs = 150;

    private final Gamepad.RumbleEffect readyRumble = new Gamepad.RumbleEffect.Builder().addStep(0, 1, 150).build();
    private final Gamepad.RumbleEffect fullRumble = new Gamepad.RumbleEffect.Builder().addStep(1, 0, 120).addStep(0, 0, 80).addStep(1, 0, 120).build();
    private final Gamepad.RumbleEffect killedRumble = new Gamepad.RumbleEffect.Builder().addStep(1, 1, 500).build();

    private final CachingServo lgbt, rgba;
    private Gamepad[] pads = new Gamepad[0];
    private Color color = Color.OFF, shown;
    private long flashUntil;

    public Feedback(HardwareMap hMap) {
        lgbt = new CachingServo(hMap, "lgbt");
        rgba = new CachingServo(hMap, "rgba");
        lgbt.setPwm(600, 2400);
        rgba.setPwm(600, 2400);
    }

    public void setGamepads(Gamepad... pads) {
        this.pads = pads;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void ready() {
        rumble(readyRumble);
    }

    public void full() {
        rumble(fullRumble);
        flash();
    }

    public void killed() {
        rumble(killedRumble);
    }

    public void flash() {
        flashUntil = System.currentTimeMillis() + (long) flashMs;
    }

    private void rumble(Gamepad.RumbleEffect effect) {
        for (Gamepad pad : pads)
            pad.runRumbleEffect(effect);
    }

    @Override
    public void write() {
        long now = System.currentTimeMillis();
        Color next = now < flashUntil ? (now / (long) blinkMs % 2 == 0 ? Color.WHITE : Color.OFF) : color;
        lgbt.set(next.pos);
        rgba.set(next.pos);
        if (next != shown)
            for (Gamepad pad : pads)
                pad.setLedColor(next.r, next.g, next.b, Gamepad.LED_DURATION_CONTINUOUS);
        shown = next;
    }

    @Override
    public void debug(Telemetry telemetry) {
        telemetry.addData("Feedback", shown);
    }
}
