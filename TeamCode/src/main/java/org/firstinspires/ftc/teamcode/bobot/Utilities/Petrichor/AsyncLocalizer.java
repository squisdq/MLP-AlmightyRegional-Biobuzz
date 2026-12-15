package org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor;

import com.pedropathing.localization.Localizer;
import com.pedropathing.localization.MotionState;
import com.pedropathing.math.Pose;

import java.util.concurrent.atomic.AtomicReference;

public class AsyncLocalizer implements Localizer {
    private final Localizer localizer;
    private final AtomicReference<Pose> request = new AtomicReference<>();
    private volatile MotionState state;

    public AsyncLocalizer(Localizer localizer){
        this.localizer = localizer;
        PetrichorCore.add(this);
    }

    void tick(){
        Pose pose = request.getAndSet(null);
        if(pose != null)
            localizer.setPose(pose);
        localizer.update();
        state = localizer.state();
    }

    @Override
    public void setPose(Pose pose){
        if(PetrichorCore.on())
            request.set(pose);
        else
            localizer.setPose(pose);
    }

    @Override
    public MotionState state(){
        MotionState s = state;
        return PetrichorCore.on() && s != null ? s : localizer.state();
    }

    @Override
    public void update(){
        if(!PetrichorCore.on())
            localizer.update();
    }

    @Override
    public void reset(){
        localizer.reset();
    }
}
