package it.pissir.uscita.manuale;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pissir.uscita.manuale.device.CassaService;
import it.pissir.uscita.manuale.device.DisplayService;
import it.pissir.uscita.manuale.model.PagamentoEvent;
import it.pissir.uscita.manuale.model.UscitaRequest;
import it.pissir.uscita.manuale.model.UscitaResponse;
import it.pissir.uscita.manuale.mqtt.MqttClientManager;
import it.pissir.uscita.manuale.mqtt.TopicRegistry;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;

import java.time.LocalDateTime;

public class UscitaManualeApp {

    public static void main(String[] args) throws Exception {

        String brokerUrl = System.getProperty("broker", "tcp://localhost:1883");
        String casello = System.getProperty("casello", "AL");
        String deviceId = "uscita-manuale-" + casello;

        ObjectMapper mapper = new ObjectMapper();
        DisplayService display = new DisplayService();
        CassaService cassa = new CassaService();

        try (MqttClientManager mqtt = new MqttClientManager(brokerUrl, deviceId)) {
            mqtt.connect();

            System.out.println("[USCITA_MANUALE] In ascolto biglietti...");

            // Simulazione guidatore
            mqtt.subscribe(
                TopicRegistry.userInsertTicket(casello),
                (topic, msg) -> {
                    String ticketId = new String(msg.getPayload());

                    UscitaRequest req = new UscitaRequest();
                    req.deviceId = deviceId;
                    req.ticketId = ticketId;
                    req.caselloUscita = casello;
                    req.timestamp = LocalDateTime.now().toString();

                    mqtt.publish(
                        TopicRegistry.uscitaRequest(casello),
                        mapper.writeValueAsString(req)
                    );
                }
            );

            // Risposta dal management
            mqtt.subscribe(
                TopicRegistry.managementResponse(deviceId),
                (topic, msg) -> {
                    UscitaResponse res =
                        mapper.readValue(msg.getPayload(), UscitaResponse.class);

                    display.mostra(res);

                    double pagato = cassa.riceviPagamento(res.importo);

                    PagamentoEvent ev = new PagamentoEvent();
                    ev.ticketId = res.ticketId;
                    ev.importoPagato = pagato;

                    mqtt.publish(
                        TopicRegistry.uscitaPaid(casello),
                        mapper.writeValueAsString(ev)
                    );

                    System.out.println("[USCITA_MANUALE] Sbarra aperta ✅");
                }
            );

            while (true) Thread.sleep(1000);
        }
    }
}
