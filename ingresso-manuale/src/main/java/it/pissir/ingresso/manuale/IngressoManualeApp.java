package it.pissir.ingresso.manuale;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.pissir.ingresso.manuale.device.CameraService;
import it.pissir.ingresso.manuale.device.TicketService;
import it.pissir.ingresso.manuale.model.IngressoEvent;
//import it.pissir.management.model.IngressoEvent;
import it.pissir.ingresso.manuale.mqtt.MqttClientManager;
import it.pissir.ingresso.manuale.mqtt.TopicRegistry;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;

import java.time.LocalDateTime;

public class IngressoManualeApp {

    public static void main(String[] args) throws Exception {
        
        // ✅ CAMBIATO: Usa caselloId invece di nome
        String brokerUrl = System.getProperty("broker", "tcp://localhost:1883");
        int caselloId = Integer.parseInt(System.getProperty("caselloId", "1"));
        String deviceId = "ingresso-manuale-" + caselloId;

        TicketService ticketService = new TicketService(caselloId);
        CameraService cameraService = new CameraService();

        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule());

        String topicUserRequest = TopicRegistry.userRequestTicket(caselloId);
        String topicEnter = TopicRegistry.ingressoManualeEnter(caselloId);

        try (MqttClientManager mqtt = new MqttClientManager(brokerUrl, deviceId)) {
            mqtt.connect();
            
            System.out.println("[INGRESSO_MANUALE] Connesso a " + brokerUrl);
            System.out.println("[INGRESSO_MANUALE] CaselloID=" + caselloId + " deviceId=" + deviceId);
            System.out.println("[INGRESSO_MANUALE] In attesa richieste su: " + topicUserRequest);

            IMqttMessageListener onRequest = (topic, msg) -> {
                // 1) genera ticket
                String ticketId = ticketService.generaTicketId();
                
                // 2) leggi targa
                String targa = cameraService.leggiTarga();
                String timestamp = LocalDateTime.now().toString();
                
                // 3) crea evento con caselloId (int)
                IngressoEvent ev = new IngressoEvent(
                    deviceId,
                    ticketId,
                    targa,
                    caselloId,    // ✅ int invece di String!
                    timestamp
                );

                String json = om.writeValueAsString(ev);

                // 4) pubblica verso management
                mqtt.publish(topicEnter, json);

                System.out.println("[INGRESSO_MANUALE] Richiesta ricevuta -> pubblicato ENTER");
                System.out.println("  Topic: " + topicEnter);
                System.out.println("  Payload: " + json);
                System.out.println("[INGRESSO_MANUALE] (sim) Sbarra aperta ✅");
            };

            mqtt.subscribe(topicUserRequest, onRequest);

            // keep-alive
            while (mqtt.isConnected()) {
                Thread.sleep(1000);
            }
        }
    }
}