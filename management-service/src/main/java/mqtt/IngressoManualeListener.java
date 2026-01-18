package mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.org.apache.xerces.internal.util.URI;

import it.pissir.management.model.IngressoEvent;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttMessage;

/*public class IngressoManualeListener implements IMqttMessageListener {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        String payload = new String(message.getPayload());

        IngressoEvent ev = mapper.readValue(payload, IngressoEvent.class);

        System.out.println("=== INGRESSO MANUALE RICEVUTO ===");
        System.out.println("Topic: " + topic);
        System.out.println("Device: " + ev.deviceId);
        System.out.println("Ticket: " + ev.ticketId);
        System.out.println("Targa: " + ev.targa);
        System.out.println("Casello: " + ev.caselloIngresso);
        System.out.println("Timestamp: " + ev.timestamp);
        System.out.println("================================");
    }
}*/


public class IngressoManualeListener implements IMqttMessageListener {
    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        String json = new String(message.getPayload());

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:9090/api/ingresso/manuale"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("[MANAGEMENT] Ingresso manuale inoltrato alla REST");
    }
}

























































/*package mqtt

import com.google.gson.Gson;

import persistence.Database;

import org.eclipse.paho.client.mqttv3.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public class IngressoManualeListener {

    private final Database db;
    private final Gson gson = new Gson();

    public IngressoManualeListener(Database db) {
        this.db = db;
        start();
    }

    private void start() {
        try {
            MqttClient client = new MqttClient(
                    "tcp://localhost:1883",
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
                        case "casello/ingresso/manuale":
                            db.registraIngresso(targa, casello);
                            break;
                        case "casello/uscita/manuale":
                        	//richiamanre Mqttpayment per il pagamento quando paymanet da ok allora registro luscita 
                            db.registraUscita(targa, casello);
                            break;
                         // -------- TELEPASS --------

                        case "casello/ingresso/telepass":
                            db.registraIngressoTelepass(targa, casello);
                            break;

                        case "casello/uscita/telepass":
                            db.registraUscitaTelepass(targa, casello);
                            break;

                        default:
                            System.out.println("⚠️ Topic non gestito: " + topic);
                        
                    }
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {}
            });

            client.connect();
            client.subscribe("casello/ingresso/manuale");
            client.subscribe("casello/uscita/manuale");
            //telepass
            client.subscribe("casello/ingresso/telepass");
            client.subscribe("casello/uscita/telepass");


            System.out.println("📡 MQTT listener attivo");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}*/
