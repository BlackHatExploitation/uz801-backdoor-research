package com.wowi.nanoweb.services.field.wan;

import android.app.Application;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.telephony.TelephonyManager;
import android.util.Log;
import com.wowi.nanoweb.data.Config;
import com.wowi.nanoweb.services.IQuery;
import com.wowi.nanoweb.services.RebootSystem;
import com.wowi.nanoweb.services.field.mobile.SimCardState;
import com.wowi.nanoweb.services.field.time.SystemRunTime;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: /private/tmp/uz801_web/extracted/classes.dex */
public class InternetState implements IQuery {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static boolean connected = false;
    private static long counterInterval = ((Long) new TestInterval().query("")).longValue();
    private static boolean firstConnected = false;
    private static boolean testing = false;

    static /* synthetic */ long access$010() {
        long j = counterInterval;
        counterInterval = j - 1;
        return j;
    }

    @Override // com.wowi.nanoweb.services.IQuery
    public Object query(String str) {
        return queryDataState() == 2 ? "connected" : "disconnected";
    }

    public static boolean waitFor(Process process, long j, TimeUnit timeUnit) throws InterruptedException {
        long jNanoTime = System.nanoTime();
        long nanos = timeUnit.toNanos(j);
        do {
            try {
                process.exitValue();
                return true;
            } catch (IllegalThreadStateException unused) {
                if (nanos > 0) {
                    Thread.sleep(Math.min(TimeUnit.NANOSECONDS.toMillis(nanos) + 1, 100L));
                }
                nanos = timeUnit.toNanos(j) - (System.nanoTime() - jNanoTime);
            }
        } while (nanos > 0);
        return false;
    }

    public static final boolean isNodeReachable(String str) {
        try {
            Process processExec = Runtime.getRuntime().exec("ping -c 1 " + str);
            if (!waitFor(processExec, 5000L, TimeUnit.MILLISECONDS)) {
                Log.e("TestConnect", str + " is unreachable (timeout)");
                processExec.destroy();
                return false;
            }
            boolean z = processExec.exitValue() == 0;
            if (!z) {
                Log.e("TestConnect", str + " is unreachable");
            } else {
                Log.d("TestConnect", str + " is reachable");
            }
            processExec.destroy();
            return z;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    private int queryDataState() {
        return ((TelephonyManager) getActivity().getSystemService("phone")).getDataState();
    }

    public boolean is4GAvailable() {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) getActivity().getSystemService("connectivity")).getActiveNetworkInfo();
        if (activeNetworkInfo == null || activeNetworkInfo.getType() != 0 || ((TelephonyManager) getActivity().getSystemService("phone")).getNetworkType() != 13) {
            return false;
        }
        firstConnected = true;
        return true;
    }

    private Context getActivity() {
        Application application = null;
        try {
            application = (Application) Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, (Object[]) null);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e2) {
            e2.printStackTrace();
        } catch (NoSuchMethodException e3) {
            e3.printStackTrace();
        } catch (InvocationTargetException e4) {
            e4.printStackTrace();
        }
        return application.getApplicationContext();
    }

    public static void startTest() {
        new Timer().schedule(new TimerTask() { // from class: com.wowi.nanoweb.services.field.wan.InternetState.1
            private void test() {
                try {
                    Log.d("TestConnect", "counterInterval: " + InternetState.counterInterval);
                    if (((Long) new SystemRunTime().query("")).longValue() < 60) {
                        long unused = InternetState.counterInterval = ((Long) new TestInterval().query("")).longValue();
                        Log.d("TestConnect", "SystemRunTime: " + ((Long) new SystemRunTime().query("")).longValue());
                        Log.d("TestConnect", "set counterInterval: " + InternetState.counterInterval);
                        return;
                    }
                    if ("invalid".equals(new SimCardState().query(""))) {
                        long unused2 = InternetState.counterInterval = ((Long) new TestInterval().query("")).longValue();
                        Log.d("TestConnect", "SIM Card invalid counterInterval: " + InternetState.counterInterval);
                        return;
                    }
                    if (!((Boolean) new TestConnect().query("")).booleanValue()) {
                        long unused3 = InternetState.counterInterval = ((Long) new TestInterval().query("")).longValue();
                        Log.d("TestConnect", "testConnect off. invalid counterInterval: " + InternetState.counterInterval);
                        return;
                    }
                    if (!InternetState.firstConnected) {
                        if (((Long) new SystemRunTime().query("")).longValue() > 300 && !new InternetState().query("").equals("connected")) {
                            Log.e("TestConnect", "5 min: not connected reboot");
                            new RebootSystem().call(null);
                        }
                        long unused4 = InternetState.counterInterval = ((Long) new TestInterval().query("")).longValue();
                        Log.d("TestConnect", "firstConnected false. invalid counterInterval: " + InternetState.counterInterval);
                        return;
                    }
                    InternetState.access$010();
                    if (InternetState.counterInterval == 0) {
                        long unused5 = InternetState.counterInterval = ((Long) new TestInterval().query("")).longValue();
                        for (int i = 0; i < ((Long) new TestTimes().query("")).longValue(); i++) {
                            boolean unused6 = InternetState.connected = InternetState.isNodeReachable(Config.inst().getString("pingAddress1", "114.114.114.114")) || InternetState.isNodeReachable(Config.inst().getString("pingAddress2", "8.8.8.8")) || InternetState.isNodeReachable(Config.inst().getString("pingAddress3", "www.baidu.com"));
                            if (InternetState.connected) {
                                break;
                            }
                        }
                        if (!InternetState.connected) {
                            Log.e("TestConnect", "not connected reboot");
                            new RebootSystem().call(null);
                        } else {
                            Log.d("TestConnect", "connected OK");
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                if (((Long) new SystemRunTime().query("")).longValue() >= 300 && !InternetState.testing) {
                    boolean unused = InternetState.testing = true;
                    test();
                    boolean unused2 = InternetState.testing = false;
                }
            }
        }, 5000L, 1000L);
    }
}
