package it.pissir.ingresso.telepass;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.pissir.ingresso.telepass.device.CameraService;
import it.pissir.ingresso.telepass.model.IngressoTelepassEvent;
import it.pissir.ingresso.telepass.mqtt.MqttClientManager;
import it.pissir.ingresso.telepass.mqtt.TopicRegistry;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;

import java.time.LocalDateTime;

/**
 * Microservizio per ingresso telepass
 * Più semplice del manuale: non genera biglietti!
 */
public class IngressoTelepassApp {

    public static void main(String[] args) throws Exception {
        
        String brokerUrl = System.getProperty("broker", "tcp://localhost:1883");
        int caselloId = Integer.parseInt(System.getProperty("caselloId", "1"));
        String deviceId = "ingresso-telepass-" + caselloId;

        CameraService cameraService = new CameraService();

        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());

        String topicUserRequest = TopicRegistry.userRequestTelepass(caselloId);
        String topicEnter = TopicRegistry.ingressoTelepassEnter(caselloId);

        try (MqttClientManager mqtt = new MqttClientManager(brokerUrl, deviceId)) {
            mqtt.connect();
            
            System.out.println("[INGRESSO_TELEPASS] Connesso a " + brokerUrl);
            System.out.println("[INGRESSO_TELEPASS] CaselloID=" + caselloId + " deviceId=" + deviceId);
            System.out.println("[INGRESSO_TELEPASS] In attesa richieste su: " + topicUserRequest);

            IMqttMessageListener onRequest = (topic, msg) -> {
                
                // Parse messaggio: il telepass invia il suo ID
                String payload = new String(msg.getPayload());
                
                // Esempio payload: "TP-12345" (solo l'ID telepass)
                String telepassId = payload.trim();
                
                // Leggi targa dalla telecamera
                String targa = cameraService.leggiTarga();
                String timestamp = LocalDateTime.now().toString();
                
                // Crea evento
                IngressoTelepassEvent ev = new IngressoTelepassEvent(
                    deviceId,
                    telepassId,
                    targa,
                    caselloId,
                    timestamp
                );

                String json = om.writeValueAsString(ev);

                // Pubblica verso management
                mqtt.publish(topicEnter, json);

                System.out.println("[INGRESSO_TELEPASS] Richiesta ricevuta -> pubblicato ENTER");
                System.out.println("  Topic: " + topicEnter);
                System.out.println("  Telepass ID: " + telepassId);
                System.out.println("  Targa: " + targa);
                System.out.println("[INGRESSO_TELEPASS] (sim) Sbarra aperta ✅");
            };

            mqtt.subscribe(topicUserRequest, onRequest);

            // keep-alive
            while (mqtt.isConnected()) {
                Thread.sleep(1000);
            }
        }
    }
}