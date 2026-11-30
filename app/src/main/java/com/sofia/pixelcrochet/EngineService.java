package com.sofia.pixelcrochet;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.ResultReceiver;

import androidx.annotation.Nullable;

import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

/** Runs Python in :engine. Cancellation kills only that isolated process. */
public class EngineService extends Service {
    public static final String ACTION_RUN = "com.sofia.pixelcrochet.RUN";
    public static final String ACTION_CANCEL = "com.sofia.pixelcrochet.CANCEL";
    public static final int RESULT_OK = 1;
    public static final int RESULT_ERROR = 2;
    public static final int RESULT_CANCELLED = 3;
    private ResultReceiver runningReceiver;
    private volatile boolean running;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_NOT_STICKY;
        if (ACTION_CANCEL.equals(intent.getAction())) {
            cancelComputation();
            return START_NOT_STICKY;
        }
        if (!ACTION_RUN.equals(intent.getAction()) || running) return START_NOT_STICKY;

        runningReceiver = intent.getParcelableExtra("receiver");
        final String operation = intent.getStringExtra("operation");
        final String params = intent.getStringExtra("params");
        running = true;
        Thread worker = new Thread(() -> {
            try {
                if (!Python.isStarted()) Python.start(new AndroidPlatform(getApplicationContext()));
                Python python = Python.getInstance();
                PyObject runner = python.getModule("runner");
                String result = runner.callAttr(operation, params).toString();
                Bundle bundle = new Bundle();
                bundle.putString("result", result);
                sendResult(RESULT_OK, bundle);
            } catch (Throwable error) {
                Bundle bundle = new Bundle();
                bundle.putString("error", String.valueOf(error.getMessage() == null ? error : error.getMessage()));
                sendResult(RESULT_ERROR, bundle);
            } finally {
                running = false;
                stopSelf();
            }
        }, "pixelcrochet-python");
        worker.start();
        return START_NOT_STICKY;
    }

    private void cancelComputation() {
        if (!running) return;
        sendResult(RESULT_CANCELLED, new Bundle());
        running = false;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            android.os.Process.killProcess(android.os.Process.myPid());
        }, 180);
    }

    private void sendResult(int code, Bundle bundle) {
        ResultReceiver receiver = runningReceiver;
        if (receiver != null) receiver.send(code, bundle);
        runningReceiver = null;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
