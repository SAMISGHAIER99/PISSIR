package mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import persistence.Database;

import java.util.Map;

/**
 * Listener per uscite telepass
 * Topic: pissir/uscita/telepass/+/exit
 * 
 * Molto più semplice: niente richiesta, niente pagamento!
 * La sbarra si apre subito, il pagamento sarà riscosso dopo.
 */
public class UscitaTelepassListener implements IMqttMessageListener {

    private final Database db;

    public UscitaTelepassListener() {
        this.db = new Database();
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        
        String payload = new String(message.getPayload());
        
        System.out.println("[MANAGEMENT] 📡 Ricevuto uscita TELEPASS");
        System.out.println("  Topic: " + topic);
        System.out.println("  Payload: " + payload);

        // Parse JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> data = mapper.readValue(payload, Map.class);

        String targa = (String) data.get("targa");
        
        // Estrai caselloId dal topic: pissir/uscita/telepass/4/exit → 4
        String[] parts = topic.split("/");
        int caselloUscitaId = Integer.parseInt(parts[3]);

        // Registra uscita telepass (calcola pedaggio ma non lo paga subito)
        db.registraUscitaTelepass(targa, caselloUscitaId);

        System.out.println("✅ Uscita TELEPASS registrata");
        System.out.println("  Targa: " + targa);
        System.out.println("  Casello uscita: " + caselloUscitaId);
        System.out.println("  💳 Pedaggio sarà addebitato successivamente");
    }
}