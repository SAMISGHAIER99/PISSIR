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

        // ✅ CAMBIATO: Usa caselloId invece di nome
        String brokerUrl = System.getProperty("broker", "tcp://localhost:1883");
        int caselloId = Integer.parseInt(System.getProperty("caselloId", "1"));
        String deviceId = "uscita-manuale-" + caselloId;

        ObjectMapper mapper = new ObjectMapper();
        DisplayService display = new DisplayService();
        CassaService cassa = new CassaService();

        try (MqttClientManager mqtt = new MqttClientManager(brokerUrl, deviceId)) {
            mqtt.connect();

            System.out.println("[USCITA_MANUALE] Connesso a " + brokerUrl);
            System.out.println("[USCITA_MANUALE] CaselloID=" + caselloId + " deviceId=" + deviceId);
            System.out.println("[USCITA_MANUALE] In ascolto biglietti...");

            // 1) Simulazione guidatore che inserisce biglietto
            mqtt.subscribe(
                TopicRegistry.userInsertTicket(caselloId),
                (topic, msg) -> {
                    String ticketId = new String(msg.getPayload());

                    System.out.println("[USCITA_MANUALE] 🎫 Biglietto inserito: " + ticketId);

                    // Crea richiesta con caselloId (int)
                    UscitaRequest req = new UscitaRequest();
                    req.deviceId = deviceId;
                    req.ticketId = ticketId;
                    req.caselloUscitaId = caselloId;  // ✅ int invece di String
                    req.timestamp = LocalDateTime.now().toString();

                    mqtt.publish(
                        TopicRegistry.uscitaRequest(caselloId),
                        mapper.writeValueAsString(req)
                    );

                    System.out.println("[USCITA_MANUALE] ⏳ Richiesta info inviata al management...");
                }
            );

            // 2) Risposta dal management con tariffa
            mqtt.subscribe(
                TopicRegistry.managementResponse(deviceId),
                (topic, msg) -> {
                    UscitaResponse res = mapper.readValue(msg.getPayload(), UscitaResponse.class);

                    System.out.println("[USCITA_MANUALE] 💰 Risposta ricevuta dal management:");
                    System.out.println("  Targa: " + res.targa);
                    System.out.println("  Importo: €" + res.importo);

                    display.mostra(res);

                    // Simula pagamento
                    //qui devo vedere la tariffa tra netrata e uscita del casello nel db e prendere la tariffa 
                    double pagato = cassa.riceviPagamento(res.importo);

                    // Conferma pagamento
                    PagamentoEvent ev = new PagamentoEvent();
                    //qui devo confermare lusita nel db 
                    ev.ticketId = res.ticketId;
                    ev.importoPagato = pagato;

                    mqtt.publish(
                        TopicRegistry.uscitaPaid(caselloId),
                        mapper.writeValueAsString(ev)
                    );

                    System.out.println("[USCITA_MANUALE] ✅ Sbarra aperta - Buon viaggio!");
                }
            );

            // keep-alive
            while (true) Thread.sleep(1000);
        }
    }
}