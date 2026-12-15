package org.firstinspires.ftc.teamcode.bobot.Utilities.Input;

import com.pedropathing.ivy.Command;

import java.util.ArrayList;
import java.util.List;

public class BindMap {
    private final List<Runnable> binds = new ArrayList<>();
    private final List<Command> held = new ArrayList<>();

    public BindMap onRise(Button button, Runnable r) {
        binds.add(() -> { if (button.rising) r.run(); });
        return this;
    }

    public BindMap onFall(Button button, Runnable r) {
        binds.add(() -> { if (button.falling) r.run(); });
        return this;
    }

    public BindMap onClick(Button button, Runnable r) {
        binds.add(() -> { if (button.click) r.run(); });
        return this;
    }

    public BindMap onDoubleClick(Button button, Runnable r) {
        binds.add(() -> { if (button.doubleClick) r.run(); });
        return this;
    }

    public BindMap onHold(Button button, Runnable r) {
        binds.add(() -> { if (button.hold) r.run(); });
        return this;
    }

    public BindMap whileDown(Button button, Runnable r) {
        binds.add(() -> { if (button.down) r.run(); });
        return this;
    }

    public BindMap onRise(Button button, Command c) {
        return onRise(button, () -> schedule(c));
    }

    public BindMap onFall(Button button, Command c) {
        return onFall(button, () -> schedule(c));
    }

    public BindMap onClick(Button button, Command c) {
        return onClick(button, () -> schedule(c));
    }

    public BindMap onDoubleClick(Button button, Command c) {
        return onDoubleClick(button, () -> schedule(c));
    }

    public BindMap onHold(Button button, Command c) {
        return onHold(button, () -> schedule(c));
    }

    public BindMap whileDown(Button button, Command c) {
        held.add(c);
        binds.add(() -> {
            if (button.rising) schedule(c);
            if (button.falling) c.cancel();
        });
        return this;
    }

    public BindMap toggle(Button button, Command c) {
        held.add(c);
        return onRise(button, () -> {
            if (c.isScheduled()) c.cancel();
            else c.schedule();
        });
    }

    void update() {
        for (Runnable bind : binds) bind.run();
    }

    void deactivate() {
        for (Command c : held) c.cancel();
    }

    private static void schedule(Command c) {
        if (!c.isScheduled()) c.schedule();
    }
}
