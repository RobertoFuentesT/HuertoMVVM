package cl.ist.huertomvvm.data;

import android.util.Log;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

public class MqttManager {
    private static final String TAG = "MqttManager";
    private MqttClient client;
    private String serverUri;
    private MqttCallback externalCallback;
    private boolean isConnected = false;

    public MqttManager(String brokerIp, int port) {
        this.serverUri = "tcp://" + brokerIp + ":" + port;
    }

    public void connect() {
        new Thread(() -> {
            try {
                client = new MqttClient(serverUri,
                        "AndroidHXH_" + System.currentTimeMillis(),
                        new MemoryPersistence());

                MqttConnectOptions opts = new MqttConnectOptions();
                opts.setAutomaticReconnect(true);
                opts.setCleanSession(true);
                opts.setConnectionTimeout(10);

                client.setCallback(new MqttCallback() {
                    @Override
                    public void connectionLost(Throwable cause) {
                        isConnected = false;
                        Log.w(TAG, "Conexión perdida", cause);
                        if (externalCallback != null)
                            externalCallback.connectionLost(cause);
                    }
                    @Override
                    public void messageArrived(String topic, MqttMessage msg) {
                        try {
                            if (externalCallback != null)
                                externalCallback.messageArrived(topic, msg);
                        } catch (Exception e) {
                            Log.e(TAG, "Error en messageArrived", e);
                        }
                    }
                    @Override
                    public void deliveryComplete(IMqttDeliveryToken t) {}
                });

                client.connect(opts);
                isConnected = true;
                Log.i(TAG, "Conectado a " + serverUri);

                // Suscribir a todos los topics del huerto
                client.subscribe("huerto/#", 1);

            } catch (MqttException e) {
                Log.e(TAG, "Error al conectar", e);
                isConnected = false;
            }
        }).start();
    }

    public void publish(String topic, String message) {
        if (client != null && client.isConnected()) {
            new Thread(() -> {
                try {
                    client.publish(topic, new MqttMessage(message.getBytes()));
                } catch (MqttException e) {
                    Log.e(TAG, "Error al publicar", e);
                }
            }).start();
        }
    }

    public void setCallback(MqttCallback cb) { this.externalCallback = cb; }
    public boolean isConnected() { return isConnected && client != null && client.isConnected(); }

    public void disconnect() {
        try {
            if (client != null && client.isConnected()) client.disconnect();
        } catch (MqttException e) { Log.e(TAG, "Error disconnect", e); }
    }
}