package org.firstinspires.ftc.teamcode.bobot.Utilities.Datalog;

import android.content.Context;

import com.qualcomm.robotcore.util.WebHandlerManager;

import fi.iki.elonen.NanoHTTPD;

import org.firstinspires.ftc.ftccommon.external.WebHandlerRegistrar;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.util.Arrays;

public class DataLogWeb {
    @WebHandlerRegistrar
    public static void attach(Context context, WebHandlerManager manager) {
        manager.register("/datalog", session -> page());
        manager.register("/datalog/list", session -> list());
        manager.register("/datalog/file", DataLogWeb::file);
    }

    private static NanoHTTPD.Response page() throws IOException {
        return NanoHTTPD.newChunkedResponse(NanoHTTPD.Response.Status.OK, "text/html",
                AppUtil.getInstance().getApplication().getAssets().open("datalog/index.html"));
    }

    private static NanoHTTPD.Response list() {
        File[] files = DataLog.folder().listFiles();
        StringBuilder json = new StringBuilder("[");
        if (files != null) {
            Arrays.sort(files, (a, b) -> b.getName().compareTo(a.getName()));
            for (File file : files)
                if (file.getName().endsWith(".csv"))
                    json.append(json.length() > 1 ? "," : "").append('"').append(file.getName()).append('"');
        }
        return NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "application/json",
                json.append(']').toString());
    }

    private static NanoHTTPD.Response file(NanoHTTPD.IHTTPSession session) throws IOException {
        String query = session.getQueryParameterString();
        String name = query == null ? "" : URLDecoder.decode(query.replaceFirst("^name=", ""), "UTF-8");
        File file = new File(DataLog.folder(), name);
        if (name.contains("/") || name.contains("\\") || !file.isFile())
            return NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, NanoHTTPD.MIME_PLAINTEXT, "");
        return NanoHTTPD.newChunkedResponse(NanoHTTPD.Response.Status.OK, "text/csv", new FileInputStream(file));
    }
}
