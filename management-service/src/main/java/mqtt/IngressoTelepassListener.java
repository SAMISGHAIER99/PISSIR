package mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import persistence.Database;

import java.util.Map;

/**
 * Listener per ingressi telepass
 * Topic: pissir/ingresso/telepass/+/enter
 * 
 * Più semplice del manuale: non c'è biglietto, solo targa!
 */
public class IngressoTelepassListener implements IMqttMessageListener {

    private final Database db;

    public IngressoTelepassListener() {
        this.db = new Database();
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        
        String payload = new String(message.getPayload());
        
        System.out.println("[MANAGEMENT] 📡 Ricevuto ingresso TELEPASS");
        System.out.println("  Topic: " + topic);
        System.out.println("  Payload: " + payload);

        // Parse JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> data = mapper.readValue(payload, Map.class);

        String telepassId = (String) data.get("telepassId");
        String targa = (String) data.get("targa");
        int caselloId = ((Number) data.get("caselloId")).intValue();

        // Salva nel database (telepass = 1)
        db.registraIngressoTelepass(targa, caselloId);

        System.out.println("✅ Ingresso TELEPASS registrato");
        System.out.println("  Targa: " + targa);
        System.out.println("  Telepass ID: " + telepassId);
        System.out.println("  Casello: " + caselloId);
    }
}