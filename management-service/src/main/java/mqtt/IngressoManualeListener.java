package mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import persistence.Database;

import java.util.Map;

/**
 * Listener che gestisce gli ingressi manuali pubblicati dai dispositivi IoT
 * Topic: pissir/ingresso/manuale/+/enter
 * 
 * ✅ VERSIONE SEMPLIFICATA: usa caselloId direttamente
 */
public class IngressoManualeListener implements IMqttMessageListener {

    private final Database db;

    public IngressoManualeListener() {
        this.db = new Database();
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        
        String payload = new String(message.getPayload());
        
        System.out.println("[MANAGEMENT] 📨 Ricevuto ingresso manuale");
        System.out.println("  Topic: " + topic);
        System.out.println("  Payload: " + payload);

        // Parse JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> data = mapper.readValue(payload, Map.class);

        String ticketId = (String) data.get("ticketId");
        String targa = (String) data.get("targa");
        
        // ✅ Prendi caselloId direttamente dal JSON (è già un int!)
        int caselloId = ((Number) data.get("caselloId")).intValue();

        // Salva nel database
        db.registraIngresso(ticketId, targa, caselloId);

        System.out.println("✅ Ingresso registrato: " + targa + 
                         " @ casello ID=" + caselloId + 
                         " (ticket: " + ticketId + ")");
    }
}