package org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor;

import android.content.Context;

import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Localizer;
import com.qualcomm.ftccommon.FtcEventLoop;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpModeManagerNotifier;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.ftccommon.external.OnCreateEventLoop;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class PetrichorCore implements OpModeManagerNotifier.Notifications {
    private static final PetrichorCore instance = new PetrichorCore();
    private static final List<AsyncMotor> motors = new CopyOnWriteArrayList<>();
    private static final List<AsyncReader<?>> readers = new CopyOnWriteArrayList<>();
    private static volatile boolean on;
    private static Thread thread;

    @OnCreateEventLoop
    public static void attach(Context context, FtcEventLoop eventLoop){
        eventLoop.getOpModeManager().registerListener(instance);
    }

    static void add(AsyncMotor motor){
        motors.add(motor);
    }

    static void track(AsyncReader<?> reader){
        readers.add(reader);
    }

    @Override
    public void onOpModePreInit(OpMode opMode){
        if(opMode.getClass().getAnnotation(Petrichor.class) == null)
            return;

        HardwareMap map = opMode.hardwareMap;
        for(DcMotorEx motor : map.getAll(DcMotorEx.class)){
            DcMotorEx async = AsyncMotor.wrap(motor);
            for(String name : new ArrayList<>(map.getNamesOf(motor))){
                map.remove(name, motor);
                map.dcMotor.remove(name);
                map.dcMotor.put(name, async);
                map.put(name, async);
            }
        }

        on = true;
        thread = new Thread(() -> {
            while(on){
                for(AsyncMotor motor : motors)
                    try {
                        motor.flush();
                    } catch(RuntimeException ignored){}
                try {
                    Thread.sleep(1);
                } catch(InterruptedException e){
                    return;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void onOpModePreStart(OpMode opMode){
        if(thread == null)
            return;

        for(Class<?> type = opMode.getClass(); type != null; type = type.getSuperclass())
            for(Field field : type.getDeclaredFields())
                if(field.getType() == Follower.class)
                    try {
                        field.setAccessible(true);
                        Follower follower = (Follower) field.get(opMode);
                        Field localizer = Follower.class.getField("localizer");
                        localizer.setAccessible(true);
                        localizer.set(follower, new AsyncLocalizer((Localizer) localizer.get(follower)));
                    } catch(Exception ignored){}
    }

    @Override
    public void onOpModePostStop(OpMode opMode){
        if(thread != null){
            on = false;
            try {
                thread.join(200);
            } catch(InterruptedException ignored){}
            for(AsyncMotor motor : motors)
                try {
                    motor.stop();
                } catch(RuntimeException ignored){}
            thread = null;
        }
        for(AsyncReader<?> reader : readers)
            reader.stop();
        motors.clear();
        readers.clear();
    }
}
