package cl.ist.huertomvvm.data;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.google.gson.Gson;
import org.eclipse.paho.client.mqttv3.*;
import cl.ist.huertomvvm.model.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class HuertoRepository {
    private static HuertoRepository instance;
    private MqttManager mqtt;
    private Gson gson = new Gson();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    // LiveData observables
    private MutableLiveData<SensorData> sensorData = new MutableLiveData<>();
    private MutableLiveData<Boolean> connected = new MutableLiveData<>(false);
    private MutableLiveData<List<AccesoLog>> accesos = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<String> alertas = new MutableLiveData<>();

    private HuertoRepository() {}

    public static HuertoRepository getInstance() {
        if (instance == null) instance = new HuertoRepository();
        return instance;
    }

    public void conectar(String brokerIp, int port) {
        mqtt = new MqttManager(brokerIp, port);
        mqtt.setCallback(new MqttCallback() {
            @Override
            public void connectionLost(Throwable cause) {
                mainHandler.post(() -> connected.setValue(false));
            }
            @Override
            public void messageArrived(String topic, MqttMessage msg) {
                String payload = new String(msg.getPayload());
                mainHandler.post(() -> procesarMensaje(topic, payload));
            }
            @Override
            public void deliveryComplete(IMqttDeliveryToken t) {}
        });
        mqtt.connect();

        // Chequear conexión después de 3 segundos
        mainHandler.postDelayed(() -> connected.setValue(mqtt.isConnected()), 3000);
    }

    private void procesarMensaje(String topic, String payload) {
        try {
            if (topic.equals("huerto/sensores")) {
                SensorData data = gson.fromJson(payload, SensorData.class);
                sensorData.setValue(data);
            } else if (topic.equals("huerto/acceso")) {
                AccesoLog log = gson.fromJson(payload, AccesoLog.class);
                log.setTimestamp(new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date()));
                List<AccesoLog> lista = accesos.getValue();
                if (lista == null) lista = new ArrayList<>();
                lista.add(0, log);
                if (lista.size() > 50) lista = lista.subList(0, 50);
                accesos.setValue(lista);
            } else if (topic.equals("huerto/alerta")) {
                alertas.setValue(payload);
            }
        } catch (Exception e) {
            Log.e("Repository", "Error parsing: " + topic, e);
        }
    }

    public void enviarComando(String topic, boolean encender) {
        if (mqtt != null) mqtt.publish(topic, encender ? "ON" : "OFF");
    }

    // Getters para LiveData
    public LiveData<SensorData> getSensorData() { return sensorData; }
    public LiveData<Boolean> getConnected() { return connected; }
    public LiveData<List<AccesoLog>> getAccesos() { return accesos; }
    public LiveData<String> getAlertas() { return alertas; }

    public void desconectar() {
        if (mqtt != null) mqtt.disconnect();
    }
}