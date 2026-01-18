package mqtt;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pissir.management.model.UscitaRequest;
import it.pissir.management.model.UscitaResponse;
import org.eclipse.paho.client.mqttv3.*;

public class UscitaManualeRequestListener implements IMqttMessageListener {

    private final ObjectMapper mapper = new ObjectMapper();
    private final MqttClient client;

    public UscitaManualeRequestListener(MqttClient client) {
        this.client = client;
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        UscitaRequest req =
            mapper.readValue(message.getPayload(), UscitaRequest.class);

        System.out.println("[MANAGEMENT] Richiesta USCITA per ticket " + req.ticketId);

        // 🔧 LOGICA SIMULATA (poi la colleghiamo ai transiti)
        UscitaResponse res = new UscitaResponse();
        res.ticketId = req.ticketId;
        res.targa = "DT495DM";          // simulata
        res.caselloIngresso = "AL";     // simulato
        res.importo = 18.50;            // simulato

        String responseTopic =
            "pissir/management/response/" + req.deviceId;

        client.publish(
            responseTopic,
            new MqttMessage(mapper.writeValueAsBytes(res))
        );

        System.out.println("[MANAGEMENT] Risposta inviata a " + responseTopic);
    }
}
