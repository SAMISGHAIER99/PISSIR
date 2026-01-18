package pissir.payment;

import com.google.gson.Gson;
import org.eclipse.paho.client.mqttv3.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class MqttPayment {

    private final Database db;
    private final Gson gson = new Gson();

    public MqttPayment(Database db) {
        this.db = db;
        start();
    }

    private void start() {
        try {
            MqttClient client = new MqttClient(
                    "tcp://localhost:1884",
                    MqttClient.generateClientId()
            );

            client.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    System.err.println("❌ MQTT connection lost");
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) {
                    String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
                    System.out.println("📩 MQTT [" + topic + "] " + payload);

                    Map<String, Object> body = gson.fromJson(payload, Map.class);
                    String targa = (String) body.get("targa");
                    int casello = ((Double) body.get("casello")).intValue();

                    switch (topic) {
                        case "casello/pagamento/manuale":
                            db.registraIngresso(targa, casello);
                            break;
                        case "casello/pagemento/telepass":
                            db.registraUscita(targa, casello);
                            break;

                        default:
                            System.out.println("⚠️ Topic non gestito: " + topic);
                        
                    }
                }

                public void deliveryComplete(IMqttDeliveryToken token) {}
            });

            client.connect();
            client.subscribe("casello/pagamento/manuale");
            client.subscribe("casello/pagamento/telepass");
           

            System.out.println("📡 MQTT Payment listener attivo");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
