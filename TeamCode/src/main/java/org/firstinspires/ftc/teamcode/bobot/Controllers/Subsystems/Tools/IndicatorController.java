package org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Tools;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.bobot.Controllers.Subsystems.Subsystem;
import org.firstinspires.ftc.teamcode.bobot.Utilities.Hardware.CachingServo;

@Config
public class IndicatorController implements Subsystem {
    public enum Color { OFF, RED, ORANGE, YELLOW, SAGE, GREEN, AZURE, BLUE, INDIGO, VIOLET, WHITE }

    private final CachingServo lgbt;

    public static double OFF = 0.0, RED = 0.277, ORANGE = 0.333, YELLOW = 0.388, SAGE = 0.444,
            GREEN = 0.5, AZURE = 0.555, BLUE = 0.611, INDIGO = 0.666, VIOLET = 0.722, WHITE = 1.0;

    private Color color = Color.OFF;
    private double pos;

    public IndicatorController(HardwareMap hMap){
        lgbt = new CachingServo(hMap, "lgbt");
        setColor(Color.OFF);
    }

    public void setColor(Color color){
        this.color = color;
        setPos(toPos(color));
    }

    public void setPos(double pos){
        this.pos = Range.clip(pos, 0, 1);
    }

    @Override
    public void update(){
        lgbt.set(pos);
    }

    public void blink(Color a, Color b, double periodMs){
        setColor((System.currentTimeMillis() % (long) periodMs) < periodMs / 2 ? a : b);
    }

    public Color getColor(){
        return color;
    }

    private double toPos(Color color){
        switch (color){
            case RED:    return RED;
            case ORANGE: return ORANGE;
            case YELLOW: return YELLOW;
            case SAGE:   return SAGE;
            case GREEN:  return GREEN;
            case AZURE:  return AZURE;
            case BLUE:   return BLUE;
            case INDIGO: return INDIGO;
            case VIOLET: return VIOLET;
            case WHITE:  return WHITE;
            default:     return OFF;
        }
    }

    @Override
    public void debug(Telemetry telemetry){
        telemetry.addLine("----- INDICATOR CONTROLLER -----");
        telemetry.addData("IC: Color", color);
        telemetry.addData("IC: Pos", pos);
    }
}