package org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor;

import java.util.function.Supplier;

public class AsyncReader<T> {
    private final Thread thread;
    private volatile T value;

    public AsyncReader(Supplier<T> reader){
        thread = new Thread(() -> {
            while(!Thread.currentThread().isInterrupted())
                value = reader.get();
        });
        thread.setDaemon(true);
        thread.start();
        PetrichorCore.track(this);
    }

    public T get(){
        return value;
    }

    public void stop(){
        thread.interrupt();
    }
}
