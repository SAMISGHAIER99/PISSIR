package mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import persistence.Database;

import java.util.Map;

/**
 * Listener per conferma pagamento uscita manuale
 * Topic: pissir/uscita/manuale/+/paid
 * 
 * ✅ Estrae caselloId dal topic (es: pissir/uscita/manuale/3/paid → 3)
 */
public class UscitaManualePaidListener implements IMqttMessageListener {

    private final Database db;

    public UscitaManualePaidListener() {
        this.db = new Database();
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        
        String payload = new String(message.getPayload());
        
        System.out.println("[MANAGEMENT] 💰 Pagamento ricevuto");
        System.out.println("  Topic: " + topic);
        System.out.println("  Payload: " + payload);

        // Parse JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> data = mapper.readValue(payload, Map.class);

        String ticketId = (String) data.get("ticketId");
        double importoPagato = ((Number) data.get("importoPagato")).doubleValue();

        // ✅ Estrai caselloId dal topic: pissir/uscita/manuale/3/paid → 3
        String[] parts = topic.split("/");
        int caselloUscitaId = Integer.parseInt(parts[3]);

        // Registra uscita nel DB
        System.out.println("sono sopra registra usicta conrolla se nel DB ce ");
        db.registraUscita(ticketId, caselloUscitaId);

        System.out.println("✅ Uscita completata e salvata nel DB");
        System.out.println("  Ticket: " + ticketId);
        System.out.println("  Pagato: €" + importoPagato);
        System.out.println("  Casello uscita ID: " + caselloUscitaId);
    }
}