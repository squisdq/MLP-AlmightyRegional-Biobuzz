package org.firstinspires.ftc.teamcode.bobot.Utilities.Log;

import android.content.Context;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.util.WebHandlerManager;

import fi.iki.elonen.NanoHTTPD;

import org.firstinspires.ftc.ftccommon.external.WebHandlerRegistrar;
import org.firstinspires.ftc.robotcore.external.Telemetry;

/** Where telemetry goes besides the Driver Station. DeskDS selects it with /debug?tool=, DataLog always records. */
public class DebugTool {
    public enum Tool { logs, dashboard }

    public static volatile Tool tool = Tool.dashboard;

    @WebHandlerRegistrar
    public static void attach(Context context, WebHandlerManager manager) {
        manager.register("/debug", DebugTool::select);
    }

    public static MultipleTelemetry join(Telemetry telemetry) {
        switch (tool) {
            case dashboard:
                return new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
            default:
                return new MultipleTelemetry(telemetry);
        }
    }

    private static NanoHTTPD.Response select(NanoHTTPD.IHTTPSession session) {
        String query = session.getQueryParameterString();
        for (Tool value : Tool.values())
            if (("tool=" + value).equals(query))
                tool = value;
        return NanoHTTPD.newFixedLengthResponse(tool.name());
    }
}
