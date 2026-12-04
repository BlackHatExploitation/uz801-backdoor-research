package com.wowi.nanoweb.mqtt;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

/* JADX INFO: loaded from: /private/tmp/uz801_web/extracted/classes.dex */
public class ElinkMqttManager {
    public MqttClient client;
    private MqttConnectOptions conOpt;
    private Context context;
    private MqttCallback mCallback;
    public String[] topic;
    public static final String TAG = ElinkMqttManager.class.getSimpleName();
    private static volatile ElinkMqttManager mInstance = null;
    public static String HOST = "tcp://imei.elinktek.cn:1883";
    public static String USERNAME = "";
    public static String PASSWORD = "";
    public static String PUBLISH_TOPIC = "";
    public static String SUBSCRIBE_TOPIC = "";
    public static String UFI_DEVICE_ID = "";

    private ElinkMqttManager(Context context, ElinkMqttReponse elinkMqttReponse) {
        this.mCallback = new ElinkMqttCallbackBus(context, elinkMqttReponse);
        this.context = context;
    }

    public static ElinkMqttManager getInstance(Context context, ElinkMqttReponse elinkMqttReponse) {
        if (mInstance == null) {
            synchronized (ElinkMqttManager.class) {
                if (mInstance == null) {
                    mInstance = new ElinkMqttManager(context, elinkMqttReponse);
                }
            }
        }
        return mInstance;
    }

    public static void release() {
        try {
            if (mInstance != null) {
                mInstance.disConnect();
                mInstance = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean createConnect(String str, String str2, String str3) {
        Log.e(TAG, "subscribe topic::" + SUBSCRIBE_TOPIC);
        boolean zDoConnect = false;
        this.topic = new String[]{SUBSCRIBE_TOPIC};
        String str4 = UFI_DEVICE_ID;
        MqttClient mqttClient = this.client;
        if (mqttClient != null && mqttClient.isConnected()) {
            return true;
        }
        try {
            MqttConnectOptions mqttConnectOptions = new MqttConnectOptions();
            this.conOpt = mqttConnectOptions;
            mqttConnectOptions.setCleanSession(true);
            this.conOpt.setAutomaticReconnect(true);
            if (!TextUtils.isEmpty(str3)) {
                this.conOpt.setPassword(str3.toCharArray());
            }
            if (!TextUtils.isEmpty(str2)) {
                this.conOpt.setUserName(str2);
            }
            MqttClient mqttClient2 = new MqttClient(str, str4, new MemoryPersistence());
            this.client = mqttClient2;
            mqttClient2.setCallback(this.mCallback);
            zDoConnect = doConnect();
            this.client.subscribe(this.topic);
            Log.e(TAG, "connect & subscribe::is ok");
            return zDoConnect;
        } catch (MqttException e) {
            PASSWORD = "";
            Log.e(TAG, "MqttException code::" + e.getReasonCode());
            return zDoConnect;
        }
    }

    private boolean doConnect() {
        MqttClient mqttClient = this.client;
        if (mqttClient != null) {
            try {
                mqttClient.connect(this.conOpt);
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public boolean publish(int i, byte[] bArr) {
        Log.e(TAG, "publish topic::" + PUBLISH_TOPIC);
        try {
            if (this.client == null) {
                createConnect(HOST, USERNAME, PASSWORD);
            }
            if (!this.client.isConnected()) {
                reconnect();
            }
            MqttMessage mqttMessage = new MqttMessage(bArr);
            mqttMessage.setQos(i);
            this.client.publish(PUBLISH_TOPIC, mqttMessage);
            return true;
        } catch (MqttException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean subscribe(String str, int i) {
        MqttClient mqttClient = this.client;
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                this.client.subscribe(str, i);
                return true;
            } catch (MqttException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    private boolean subscribe(String[] strArr, int[] iArr) {
        MqttClient mqttClient = this.client;
        if (mqttClient != null && mqttClient.isConnected()) {
            try {
                this.client.subscribe(strArr, iArr);
                return true;
            } catch (MqttException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public void disConnect() throws MqttException {
        MqttClient mqttClient = this.client;
        if (mqttClient == null || !mqttClient.isConnected()) {
            return;
        }
        this.client.disconnect();
        this.client = null;
    }

    public void close() {
        MqttClient mqttClient = this.client;
        if (mqttClient == null || !mqttClient.isConnected()) {
            return;
        }
        try {
            Log.e(TAG, "===============close===============");
            this.client.disconnect();
            this.client = null;
        } catch (MqttException e) {
            Log.e(TAG, e.getMessage());
        }
    }

    private void reconnect() {
        MqttClient mqttClient = this.client;
        if (mqttClient == null || mqttClient.isConnected()) {
            return;
        }
        try {
            Log.e(TAG, "===============reconnecting===============");
            this.client.setCallback(this.mCallback);
            this.client.connect(this.conOpt);
            this.client.subscribe(this.topic);
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    public boolean isConnected() {
        MqttClient mqttClient = this.client;
        return mqttClient != null && mqttClient.isConnected();
    }
}
