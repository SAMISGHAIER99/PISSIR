package it.pissir.ingresso.manuale.mqtt;

import org.eclipse.paho.client.mqttv3.*;

import java.nio.charset.StandardCharsets;

public class MqttClientManager implements AutoCloseable {
    private final String brokerUrl;
    private final String clientId;
    private MqttClient client;

    public MqttClientManager(String brokerUrl, String clientId) {
        this.brokerUrl = brokerUrl;
        this.clientId = clientId;
    }

    public void connect() throws MqttException {
        client = new MqttClient(brokerUrl, clientId);
        MqttConnectOptions opts = new MqttConnectOptions();
        opts.setAutomaticReconnect(true);
        opts.setCleanSession(true);
        opts.setConnectionTimeout(10);
        client.connect(opts);
    }

    public void subscribe(String topic, IMqttMessageListener listener) throws MqttException {
        client.subscribe(topic, listener);
    }

    public void publish(String topic, String payloadJson) throws MqttException {
        MqttMessage msg = new MqttMessage(payloadJson.getBytes(StandardCharsets.UTF_8));
        msg.setQos(1);
        client.publish(topic, msg);
    }

    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    @Override
    public void close() throws MqttException {
        if (client != null) {
            if (client.isConnected()) client.disconnect();
            client.close();
        }
    }
}
