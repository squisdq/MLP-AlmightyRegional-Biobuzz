package org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor;

import com.pedropathing.localization.Localizer;
import com.pedropathing.localization.MotionState;
import com.pedropathing.math.Pose;

public class AsyncLocalizer implements Localizer {
    private final Localizer localizer;
    private final AsyncReader<MotionState> reader;

    public AsyncLocalizer(Localizer localizer){
        this.localizer = localizer;
        reader = new AsyncReader<>(() -> {
            localizer.update();
            return localizer.state();
        });
    }

    @Override
    public void setPose(Pose pose){
        localizer.setPose(pose);
    }

    @Override
    public MotionState state(){
        MotionState state = reader.get();
        return state != null ? state : localizer.state();
    }

    @Override
    public void update(){}

    @Override
    public void reset(){
        localizer.reset();
    }
}
