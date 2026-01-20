package it.pissir.uscita.telepass;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pissir.uscita.telepass.device.CameraService;
import it.pissir.uscita.telepass.model.UscitaTelepassEvent;
import it.pissir.uscita.telepass.mqtt.MqttClientManager;
import it.pissir.uscita.telepass.mqtt.TopicRegistry;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;

import java.time.LocalDateTime;

/**
 * Microservizio per uscita telepass
 * MOLTO PIÙ SEMPLICE del manuale:
 * - Non richiede info al management
 * - Non aspetta pagamento
 * - Sbarra si apre subito!
 */
public class UscitaTelepassApp {

    public static void main(String[] args) throws Exception {

        String brokerUrl = System.getProperty("broker", "tcp://localhost:1883");
        int caselloId = Integer.parseInt(System.getProperty("caselloId", "1"));
        String deviceId = "uscita-telepass-" + caselloId;

        ObjectMapper mapper = new ObjectMapper();
        CameraService camera = new CameraService();

        try (MqttClientManager mqtt = new MqttClientManager(brokerUrl, deviceId)) {
            mqtt.connect();

            System.out.println("[USCITA_TELEPASS] Connesso a " + brokerUrl);
            System.out.println("[USCITA_TELEPASS] CaselloID=" + caselloId + " deviceId=" + deviceId);
            System.out.println("[USCITA_TELEPASS] In ascolto trasmettitori telepass...");

            // Simulazione: il telepass trasmette richiesta di uscita
            mqtt.subscribe(
                TopicRegistry.userExitTelepass(caselloId),
                (topic, msg) -> {
                    
                    // Messaggio dal telepass: solo l'ID
                    String telepassId = new String(msg.getPayload()).trim();

                    System.out.println("[USCITA_TELEPASS] 📡 Telepass rilevato: " + telepassId);

                    // Leggi targa dalla telecamera
                    String targa = camera.leggiTarga();

                    // Crea evento di uscita
                    UscitaTelepassEvent ev = new UscitaTelepassEvent();
                    ev.deviceId = deviceId;
                    ev.telepassId = telepassId;
                    ev.targa = targa;
                    ev.caselloId = caselloId;
                    ev.timestamp = LocalDateTime.now().toString();

                    // Pubblica uscita verso management
                    mqtt.publish(
                        TopicRegistry.uscitaTelepassExit(caselloId),
                        mapper.writeValueAsString(ev)
                    );

                    System.out.println("[USCITA_TELEPASS] ✅ Uscita notificata al management");
                    System.out.println("  Targa: " + targa);
                    System.out.println("  Telepass ID: " + telepassId);
                    System.out.println("[USCITA_TELEPASS] ✅ Sbarra aperta - Buon viaggio!");
                    System.out.println("  💳 Pedaggio sarà addebitato sul conto");
                }
            );

            // keep-alive
            while (true) Thread.sleep(1000);
        }
    }
}