package mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pissir.management.model.PagamentoEvent;
import org.eclipse.paho.client.mqttv3.*;

public class UscitaManualePaidListener implements IMqttMessageListener {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        PagamentoEvent ev =
            mapper.readValue(message.getPayload(), PagamentoEvent.class);

        System.out.println("[MANAGEMENT] PAGAMENTO RICEVUTO");
        System.out.println("Ticket: " + ev.ticketId);
        System.out.println("Importo pagato: € " + ev.importoPagato);
        System.out.println("[MANAGEMENT] Transito chiuso ✅");
    }
}
