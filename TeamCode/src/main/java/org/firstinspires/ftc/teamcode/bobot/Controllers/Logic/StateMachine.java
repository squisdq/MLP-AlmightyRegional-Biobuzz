package org.firstinspires.ftc.teamcode.bobot.Controllers.Logic;

import org.firstinspires.ftc.teamcode.bobot.Utilities.Data.MLPConstants;

public class StateMachine {
    public enum State { idle, drive2shoot, open, shoot }

    private State state = State.drive2shoot;
    private boolean full, keepUp;
    private double intakeRequest;

    public void setIntake(double power) {
        intakeRequest = power;
    }

    public void setShooter(boolean on) {
        if (on && state == State.idle)
            state = State.drive2shoot;
        else if (!on && state == State.drive2shoot)
            state = State.idle;
    }

    public void setFull(boolean full) {
        if (full && !this.full)
            setShooter(true);
        this.full = full;
    }

    public void keepUp() {
        keepUp = true;
    }

    public void open() {
        state = State.open;
    }

    public void shoot() {
        state = State.shoot;
    }

    public void stopShoot() {
        intakeRequest = 0;
        keepUp = false;
        if (isShooting())
            state = State.drive2shoot;
    }

    public State getState() {
        return state;
    }

    public boolean isFull() {
        return full;
    }

    public boolean isShooterOn() {
        return state != State.idle;
    }

    public boolean isShooting() {
        return state == State.open || state == State.shoot;
    }

    public boolean isPanelDown() {
        return !keepUp && (!full || isShooting());
    }

    public double getIntakePower() {
        switch (state) {
            case open:
                return 0;
            case shoot:
                return MLPConstants.shootPower;
            default:
                return full ? Math.min(intakeRequest, 0) : intakeRequest;
        }
    }
}
