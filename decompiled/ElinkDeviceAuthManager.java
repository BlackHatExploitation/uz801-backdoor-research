package com.wowi.nanoweb;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Message;
import android.os.SystemProperties;
import android.provider.Settings;
import android.util.Log;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.wowi.nanoweb.data.Config;
import com.wowi.nanoweb.mqtt.ElinkMqttManager;
import com.wowi.nanoweb.mqtt.ElinkMqttReponse;
import com.wowi.nanoweb.services.SwitchSimCard;
import com.wowi.nanoweb.services.WechatWifiInfoApi;
import com.wowi.nanoweb.services.field.mobile.IccId;
import com.wowi.nanoweb.services.field.mobile.Imei;
import com.wowi.nanoweb.services.field.version.AppVersion;
import com.wowi.nanoweb.services.field.version.HardwareVersion;
import com.wowi.nanoweb.services.field.version.SystemVersion;
import com.wowi.nanoweb.services.field.wifi.SsidBroadcast;
import com.wowi.nanoweb.services.field.wifi.SsidName;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Random;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.fileupload.FileUploadBase;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.util.EntityUtils;

/* JADX INFO: loaded from: /private/tmp/uz801_web/extracted/classes.dex */
public class ElinkDeviceAuthManager extends Thread {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final String ACTION_CPE_FACTORYRESET = "android.intent.cpe.factoryreset";
    private static final String ACTION_CPE_REBOOT = "android.intent.cpe.reboot";
    private Context context;
    ElinkMqttReponse reponseHandler;
    private final String TAG = "ElinkDeviceAuthManager";
    private final String DEFAULT_ENCODING = "UTF-8";
    private final String url_http = "http://imei.elinktek.cn:8090/wa/v2/reportIMEI";
    private int retryCount = 0;
    private int state = -1;
    private int limitedSpeed = -1;
    String loginToken = "";
    int startupMark = 0;
    private String mIccid = "";
    private String mSSID = "";
    private int reportInterval = 300000;
    private int FAILURE_COUNT = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
    private int httpInterval = 10000;
    Handler disconnectHandler = new Handler() { // from class: com.wowi.nanoweb.ElinkDeviceAuthManager.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ElinkMqttManager.getInstance(ElinkDeviceAuthManager.this.context, ElinkDeviceAuthManager.this.reponseHandler).close();
            if (message.what == 0) {
                ElinkDeviceAuthManager.this.waitSomeSeconds(5000);
                ElinkMqttManager.PASSWORD = "";
                Log.d("ElinkDeviceAuthManager", "===========mqtt cmd disconnect & clear password");
                return;
            }
            Log.d("ElinkDeviceAuthManager", "===========mqtt device disconnect=========");
        }
    };

    public ElinkDeviceAuthManager(Context context) {
        this.reponseHandler = null;
        this.context = context;
        this.reponseHandler = new ElinkMqttReponse() { // from class: com.wowi.nanoweb.ElinkDeviceAuthManager.2
            @Override // com.wowi.nanoweb.mqtt.ElinkMqttReponse
            public void handle(String str) {
                Log.d("ElinkDeviceAuthManager", "mqtt response: " + str);
                if (str.contains("D/C/S")) {
                    Log.d("ElinkDeviceAuthManager", "===========mqtt cmd=========");
                    ElinkDeviceAuthManager.this.beginWork();
                } else if (str.contains("D/C/X")) {
                    ElinkDeviceAuthManager.this.disconnectHandler.sendEmptyMessage(0);
                }
            }
        };
    }

    public void beginWork() {
        ByteArrayEntity byteArrayEntity;
        Application application;
        JSONObject jSONObject = new JSONObject();
        try {
            String string = Settings.Global.getString(this.context.getContentResolver(), "elink_device_sn");
            if (string == null) {
                string = "";
            }
            this.mIccid = (String) new IccId().query("");
            this.mSSID = (String) new SsidName().query("");
            jSONObject.put("deviceSn", (Object) string);
            jSONObject.put("imei", new Imei().query(""));
            jSONObject.put("loginToken", (Object) "");
            jSONObject.put("iccid", (Object) this.mIccid);
            jSONObject.put("cpuId", (Object) "");
            jSONObject.put("uniqueId", (Object) SystemProperties.get("ro.serialno", ""));
            jSONObject.put("modelType", (Object) SystemProperties.get("ro.build.model_type"));
            jSONObject.put("custProj", (Object) SystemProperties.get("ro.build.cust_proj"));
            jSONObject.put("mac", (Object) SystemProperties.get("persist.wlan.mac.fromnv"));
            jSONObject.put("ssid", (Object) this.mSSID);
            if (((Boolean) new SsidBroadcast().query("")).booleanValue()) {
                jSONObject.put("ssidVisible", (Object) "1");
            } else {
                jSONObject.put("ssidVisible", (Object) "0");
            }
            jSONObject.put("hwVersion", new HardwareVersion().query(""));
            jSONObject.put("sysVersion", new SystemVersion().query(""));
            jSONObject.put("webVersion", new AppVersion().query(""));
            jSONObject.put("timeStamp", (Object) "0");
            jSONObject.put("startupMark", (Object) Integer.valueOf(this.startupMark));
            String string2 = Settings.Global.getString(this.context.getContentResolver(), "loginToken");
            if (string2 != null) {
                jSONObject.put("loginToken", (Object) string2);
            } else {
                jSONObject.put("loginToken", (Object) "");
            }
            Log.d("ElinkDeviceAuthManager", "httpPost: " + jSONObject.toString());
        } catch (JSONException e) {
            Log.e("ElinkDeviceAuthManager", e.toString());
            e.printStackTrace();
        }
        Application application2 = null;
        try {
            byteArrayEntity = new ByteArrayEntity(jSONObject.toString().getBytes("UTF-8"));
        } catch (UnsupportedEncodingException e2) {
            e2.printStackTrace();
            byteArrayEntity = null;
        }
        HttpPost httpPost = new HttpPost("http://imei.elinktek.cn:8090/wa/v2/reportIMEI");
        httpPost.setEntity(byteArrayEntity);
        httpPost.setHeader("Accept", "application/json");
        httpPost.setHeader(FileUploadBase.CONTENT_TYPE, "application/json");
        try {
            HttpResponse httpResponseExecute = new DefaultHttpClient().execute(httpPost, new BasicHttpContext());
            int statusCode = httpResponseExecute.getStatusLine().getStatusCode();
            if (statusCode == 200) {
                this.retryCount = 0;
                Settings.Global.putInt(this.context.getContentResolver(), "elink_retry_count", this.retryCount);
                byte[] byteArray = EntityUtils.toByteArray(httpResponseExecute.getEntity());
                String str = new String(byteArray, 0, byteArray.length, "UTF-8");
                Log.e("ElinkDeviceAuthManager", "responseStr: " + str);
                JSONObject object = JSON.parseObject(str);
                JSONObject jSONObject2 = object.getJSONObject("obj");
                int iIntValue = jSONObject2.getInteger("limitedSpeed").intValue();
                if (jSONObject2 != null) {
                    Settings.Global.putString(this.context.getContentResolver(), "loginToken", jSONObject2.getString("loginToken"));
                    String string3 = jSONObject2.getString("loginPassword");
                    if (string3 != null && Pattern.compile("^[!-~]{3,20}$").matcher(string3).matches()) {
                        Config.inst().putString("password", string3);
                    }
                    String string4 = jSONObject2.getString("simSwitchPassword");
                    if (string4 != null && string4.length() > 0) {
                        Settings.Global.putString(SwitchSimCard.ctx.getContentResolver(), "switchSimPwd", string4);
                    }
                    String string5 = jSONObject2.getString("wifiPassword");
                    if (string5 != null && string5.length() > 0) {
                        HashMap map = new HashMap();
                        map.put("password", Arrays.asList(string5));
                        new WechatWifiInfoApi().modifyWifi(map);
                    }
                    String string6 = jSONObject2.getString("action");
                    if ("reboot".equals(string6)) {
                        Intent intent = new Intent(ACTION_CPE_REBOOT);
                        try {
                            application = (Application) Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, (Object[]) null);
                        } catch (ClassNotFoundException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e3) {
                            e3.printStackTrace();
                            application = null;
                        }
                        Log.d("ElinkDeviceAuthManager", "reboot");
                        application.sendBroadcast(intent);
                    }
                    if ("factory-reset".equals(string6)) {
                        Intent intent2 = new Intent(ACTION_CPE_FACTORYRESET);
                        try {
                            application2 = (Application) Class.forName("android.app.ActivityThread").getMethod("currentApplication", new Class[0]).invoke(null, (Object[]) null);
                        } catch (ClassNotFoundException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e4) {
                            e4.printStackTrace();
                        }
                        application2.sendBroadcast(intent2);
                    }
                    String string7 = jSONObject2.getString("mqttClientId");
                    String string8 = jSONObject2.getString("mqttPassword");
                    ElinkMqttManager.USERNAME = string7;
                    ElinkMqttManager.PASSWORD = string8;
                    ElinkMqttManager.UFI_DEVICE_ID = string7;
                    ElinkMqttManager.PUBLISH_TOPIC = "server";
                    ElinkMqttManager.SUBSCRIBE_TOPIC = string7;
                    if (this.disconnectHandler != null) {
                        this.disconnectHandler.sendEmptyMessage(100);
                    }
                }
                int iIntValue2 = object.getInteger("state").intValue();
                if (this.state != iIntValue2 || this.limitedSpeed != Integer.valueOf(iIntValue).intValue()) {
                    this.state = iIntValue2;
                    this.limitedSpeed = Integer.valueOf(iIntValue).intValue();
                    if (iIntValue > 0) {
                        Log.d("ElinkDeviceAuthManager", "state: 限速" + iIntValue);
                        Intent intent3 = new Intent("elink.action.limitSpeed");
                        intent3.putExtra("speed", Integer.valueOf(iIntValue));
                        this.context.sendBroadcast(intent3);
                    } else {
                        Log.d("ElinkDeviceAuthManager", "state: 不限速");
                        Intent intent4 = new Intent("elink.action.limitSpeed");
                        intent4.putExtra("speed", -1);
                        this.context.sendBroadcast(intent4);
                    }
                }
                this.reportInterval = jSONObject2.getInteger("interval").intValue();
                int iIntValue3 = jSONObject2.getInteger("httpInterval").intValue();
                this.httpInterval = iIntValue3;
                if (iIntValue3 <= 0) {
                    this.httpInterval = 10000;
                }
                if (this.reportInterval <= 0) {
                    this.reportInterval = 300000;
                }
                Log.e("ElinkDeviceAuthManager", "====reportInterval=======" + this.reportInterval);
                Log.e("ElinkDeviceAuthManager", "====httpInterval=======" + this.httpInterval);
                return;
            }
            Log.e("ElinkDeviceAuthManager", "http httpResponse code:: " + statusCode);
            limitWhenRetry();
        } catch (Exception e5) {
            Log.d("ElinkDeviceAuthManager", "=====exception=====：" + e5.getMessage());
            limitWhenRetry();
        }
    }

    private void limitWhenRetry() {
        this.httpInterval = 600000;
        Log.d("ElinkDeviceAuthManager", "====failure count:：" + String.format("%d", Integer.valueOf(this.retryCount)));
        Settings.Global.putInt(this.context.getContentResolver(), "elink_retry_count", this.retryCount);
        int i = this.retryCount;
        if (i >= this.FAILURE_COUNT) {
            if ("0".equals(SystemProperties.get("persist.auth.crash.limit", "0"))) {
                Log.d("ElinkDeviceAuthManager", "====failure count:：no limit");
                return;
            }
            Log.d("ElinkDeviceAuthManager", "====failure count:：limit!!!!");
            Intent intent = new Intent("elink.action.limitSpeed");
            intent.putExtra("speed", 8192);
            this.context.sendBroadcast(intent);
            return;
        }
        this.retryCount = i + 1;
    }

    private void publishContent() {
        ElinkMqttManager.getInstance(this.context, this.reponseHandler).publish(2, "U/B\r\n".getBytes());
    }

    /* JADX WARN: Failed to build post-dominance tree
    java.lang.ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 5
    	at jadx.core.dex.visitors.blocks.DominatorTree.build(DominatorTree.java:68)
    	at jadx.core.dex.visitors.blocks.PostDominatorTree.compute(PostDominatorTree.java:32)
    	at jadx.core.dex.visitors.blocks.BlockProcessor.processBlocksTree(BlockProcessor.java:93)
    	at jadx.core.dex.visitors.blocks.BlockProcessor.visit(BlockProcessor.java:50)
     */
    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        if (!"1".equals(SystemProperties.get("persist.ufi.sn.auth.service", "0"))) {
            return;
        }
        this.retryCount = Settings.Global.getInt(this.context.getContentResolver(), "elink_retry_count", 0);
        Log.d("ElinkDeviceAuthManager", "=====polling======");
        Intent intent = new Intent("elink.action.limitSpeed");
        intent.putExtra("speed", -1);
        this.context.sendBroadcast(intent);
        int i = 0;
        int i2 = 0;
        while (true) {
            NetworkInfo activeNetworkInfo = ((ConnectivityManager) this.context.getSystemService("connectivity")).getActiveNetworkInfo();
            if (activeNetworkInfo == null || !activeNetworkInfo.isConnected()) {
                try {
                    Log.d("ElinkDeviceAuthManager", "=====cpeweb not connect!!!");
                    Thread.sleep(10000L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } else {
                int i3 = i + 1;
                if (i % 100 == 0) {
                    this.startupMark = new Random().nextInt(100000000);
                }
                String str = (String) new IccId().query("");
                String str2 = (String) new SsidName().query("");
                if (this.mSSID.length() > 0 && !str2.equals(this.mSSID)) {
                    ElinkMqttManager.PASSWORD = "";
                }
                if (this.mIccid.length() > 0 && !str.equals(this.mIccid)) {
                    ElinkMqttManager.PASSWORD = "";
                }
                if (ElinkMqttManager.PASSWORD.length() <= 0) {
                    beginWork();
                    waitSomeSeconds(this.httpInterval);
                    i2 = 0;
                } else {
                    publishContent();
                    if (ElinkMqttManager.getInstance(this.context, this.reponseHandler).isConnected()) {
                        i2 = 0;
                    } else {
                        Log.d("ElinkDeviceAuthManager", "=====reconnectedCount::" + String.valueOf(i2));
                        i2++;
                    }
                    if (i2 >= 3) {
                        ElinkMqttManager.PASSWORD = "";
                    }
                    waitSomeSeconds(this.reportInterval);
                }
                i = i3;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void waitSomeSeconds(int i) {
        try {
            Thread.sleep(i);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
