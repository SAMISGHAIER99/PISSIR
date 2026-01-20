package mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.paho.client.mqttv3.IMqttMessageListener;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import persistence.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Listener per richieste di uscita manuale
 * Topic: pissir/uscita/manuale/+/request
 * 
 * ✅ USA caselloId direttamente (int)
 */
public class UscitaManualeRequestListener implements IMqttMessageListener {

    private final Database db;
    private final MqttClient mqttClient;

    public UscitaManualeRequestListener(MqttClient client) {
        this.db = new Database();
        this.mqttClient = client;
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        
        String payload = new String(message.getPayload());
        
        System.out.println("[MANAGEMENT] 📨 Richiesta uscita manuale");
        System.out.println("  Topic: " + topic);
        System.out.println("  Payload: " + payload);

        // Parse JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> request = mapper.readValue(payload, Map.class);

        String ticketId = (String) request.get("ticketId");
        String deviceId = (String) request.get("deviceId");
        
        // ✅ caselloUscitaId è già un int nel JSON!
        int caselloUscitaId = ((Number) request.get("caselloUscitaId")).intValue();

        // Query DB per recuperare dati ingresso
        Map<String, Object> transitoData = getTransitoByTicket(ticketId);

        if (transitoData == null) {
            System.err.println("❌ Ticket non trovato: " + ticketId);
            return;
        }

        String targa = (String) transitoData.get("targa");
        int caselloIngressoId = (int) transitoData.get("casello_ingresso");
        String timestampIngresso = (String) transitoData.get("ingresso_ts");

        // Calcola tariffa
        double importo = db.getTariffa(caselloIngressoId, caselloUscitaId);

        // Prepara risposta
        Map<String, Object> response = new HashMap<>();
        response.put("ticketId", ticketId);
        response.put("targa", targa);
        response.put("caselloIngressoId", caselloIngressoId);  // ✅ int
        response.put("timestampIngresso", timestampIngresso);
        response.put("importo", importo);

        String responseJson = mapper.writeValueAsString(response);

        // Pubblica risposta verso dispositivo specifico
        String responseTopic = "pissir/management/response/" + deviceId;
        
        MqttMessage responseMsg = new MqttMessage(responseJson.getBytes());
        responseMsg.setQos(1);
        
        mqttClient.publish(responseTopic, responseMsg);

        System.out.println("✅ Risposta inviata su: " + responseTopic);
        System.out.println("  Casello ingresso: " + caselloIngressoId);
        System.out.println("  Casello uscita: " + caselloUscitaId);
        System.out.println("  Importo: €" + importo);
    }

    /**
     * Recupera transito dal DB tramite ticket_id
     */
    private Map<String, Object> getTransitoByTicket(String ticketId) {
        String sql = """
            SELECT targa, casello_ingresso, ingresso_ts
            FROM transiti
            WHERE ticket_id = ? AND uscita_ts IS NULL
        """;

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:src/main/resources/pissir.db");
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ticketId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Map<String, Object> data = new HashMap<>();
                data.put("targa", rs.getString("targa"));
                data.put("casello_ingresso", rs.getInt("casello_ingresso"));
                data.put("ingresso_ts", rs.getString("ingresso_ts"));
                return data;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}