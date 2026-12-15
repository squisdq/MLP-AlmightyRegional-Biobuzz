package org.firstinspires.ftc.teamcode.bobot.Utilities.Petrichor;

import android.content.Context;

import com.qualcomm.ftccommon.FtcEventLoop;
import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpModeManagerNotifier;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.ftccommon.external.OnCreateEventLoop;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class PetrichorCore implements OpModeManagerNotifier.Notifications {
    private static final PetrichorCore instance = new PetrichorCore();
    private static final List<AsyncMotor> motors = new CopyOnWriteArrayList<>();
    private static final List<AsyncServo> servos = new CopyOnWriteArrayList<>();
    private static final List<AsyncLocalizer> localizers = new CopyOnWriteArrayList<>();
    private static final List<AsyncVoltage> voltages = new CopyOnWriteArrayList<>();
    private static List<LynxModule> hubs = new ArrayList<>();
    private static volatile boolean on;
    private static Thread thread;

    public static double slowMs = 50;
    public static volatile double hz, readMs, writeMs;
    public static volatile String error = "";

    @OnCreateEventLoop
    public static void attach(Context context, FtcEventLoop eventLoop){
        eventLoop.getOpModeManager().registerListener(instance);
    }

    public static boolean on(){
        return on;
    }

    static void add(AsyncMotor motor){
        motors.add(motor);
    }

    static void add(AsyncLocalizer localizer){
        localizers.add(localizer);
    }

    static void add(AsyncServo servo){
        servos.add(servo);
    }

    static void add(AsyncVoltage voltage){
        voltages.add(voltage);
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

        for(ServoImplEx servo : map.getAll(ServoImplEx.class)){
            ServoImplEx async = new AsyncServo(servo);
            for(String name : new ArrayList<>(map.getNamesOf(servo))){
                map.remove(name, servo);
                map.servo.remove(name);
                map.servo.put(name, async);
                map.put(name, async);
            }
        }

        for(VoltageSensor sensor : map.getAll(VoltageSensor.class)){
            VoltageSensor async = AsyncVoltage.wrap(sensor);
            for(String name : new ArrayList<>(map.getNamesOf(sensor))){
                map.remove(name, sensor);
                map.voltageSensor.remove(name);
                map.voltageSensor.put(name, async);
                map.put(name, async);
            }
        }

        hubs = map.getAll(LynxModule.class);
        for(LynxModule hub : hubs)
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.MANUAL);

        on = true;
        thread = new Thread(() -> {
            long last = System.nanoTime(), slow = 0;
            while(on){
                long t0 = System.nanoTime();
                try {
                    for(LynxModule hub : hubs)
                        hub.clearBulkCache();
                    for(AsyncMotor motor : motors)
                        motor.refresh();
                    for(AsyncLocalizer localizer : localizers)
                        localizer.tick();
                    if(t0 - slow > slowMs * 1e6){
                        slow = t0;
                        for(AsyncVoltage voltage : voltages)
                            voltage.poll();
                        for(AsyncMotor motor : motors)
                            motor.poll();
                    }
                    long t1 = System.nanoTime();
                    for(AsyncMotor motor : motors)
                        motor.flush();
                    for(AsyncServo servo : servos)
                        servo.flush();
                    long t2 = System.nanoTime();
                    readMs = (t1 - t0) / 1e6;
                    writeMs = (t2 - t1) / 1e6;
                    hz = 1e9 / (t2 - last);
                    last = t2;
                    if(t2 - t0 < 1000000)
                        Thread.sleep(1);
                } catch(InterruptedException e){
                    return;
                } catch(RuntimeException e){
                    error = e.toString();
                }
            }
        });
        thread.setDaemon(true);
        thread.setPriority(Thread.MAX_PRIORITY);
        thread.start();
    }

    @Override
    public void onOpModePreStart(OpMode opMode){}

    @Override
    public void onOpModePostStop(OpMode opMode){
        on = false;
        if(thread != null){
            try {
                thread.join(200);
            } catch(InterruptedException ignored){}
            thread = null;
        }
        for(AsyncMotor motor : motors)
            try {
                motor.stop();
            } catch(RuntimeException ignored){}
        motors.clear();
        servos.clear();
        localizers.clear();
        voltages.clear();
        error = "";
    }
}
