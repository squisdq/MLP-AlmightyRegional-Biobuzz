package org.firstinspires.ftc.teamcode.bobot.Utilities.Input;

import java.util.HashMap;
import java.util.Map;

public class BindMapConsumer {
    private final Map<String, BindMap> maps = new HashMap<>();
    private BindMap active;
    private String activeName = "";

    public BindMapConsumer register(String name, BindMap map) {
        maps.put(name, map);
        if (active == null) {
            active = map;
            activeName = name;
        }
        return this;
    }

    public void switchTo(String name) {
        BindMap map = maps.get(name);
        if (map == null || map == active) return;
        if (active != null) active.deactivate();
        active = map;
        activeName = name;
    }

    public String getActive() {
        return activeName;
    }

    public void update() {
        if (active != null) active.update();
    }
}
