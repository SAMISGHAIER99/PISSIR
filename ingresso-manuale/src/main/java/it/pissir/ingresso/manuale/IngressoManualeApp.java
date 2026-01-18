package it.pissir.ingresso.manuale;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.pissir.ingresso.manuale.device.CameraService;
import it.pissir.ingresso.manuale.device.TicketService;
import it.pissir.ingresso.manuale.model.IngressoEvent;
import it.pissir.ingresso.manuale.mqtt.MqttClientManager;
import it.pissir.ingresso.manuale.mqtt.TopicRegistry;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;

import java.time.LocalDateTime;

public class IngressoManualeApp {

    public static void main(String[] args) throws Exception {
        // Config base (poi la rendiamo config da file)
        String brokerUrl = System.getProperty("broker", "tcp://localhost:1883");
        String casello = System.getProperty("casello", "AL");
        String deviceId = "ingresso-manuale-" + casello;

        TicketService ticketService = new TicketService(casello);
        CameraService cameraService = new CameraService();

        ObjectMapper om = new ObjectMapper();
        om.registerModule(new JavaTimeModule()); // per LocalDateTime

        String topicUserRequest = TopicRegistry.userRequestTicket(casello);
        String topicEnter = TopicRegistry.ingressoManualeEnter(casello);

        try (MqttClientManager mqtt = new MqttClientManager(brokerUrl, deviceId)) {
            mqtt.connect();
            System.out.println("[INGRESSO_MANUALE] Connesso a " + brokerUrl);
            System.out.println("[INGRESSO_MANUALE] Casello=" + casello + " deviceId=" + deviceId);
            System.out.println("[INGRESSO_MANUALE] In attesa richieste su: " + topicUserRequest);

            IMqttMessageListener onRequest = (topic, msg) -> {
                // 1) genera ticket
                String ticketId = ticketService.generaTicketId();
                // 2) leggi targa
                String targa = cameraService.leggiTarga();
                String timestamp = LocalDateTime.now().toString();
                // 3) crea evento
                IngressoEvent ev = new IngressoEvent(
                        deviceId,
                        ticketId,
                        targa,
                        casello,
                        timestamp
                );

                String json = om.writeValueAsString(ev);

                // 4) pubblica verso management
                mqtt.publish(topicEnter, json);

                System.out.println("[INGRESSO_MANUALE] Richiesta ricevuta -> pubblicato ENTER su " + topicEnter);
                System.out.println("  payload=" + json);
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
