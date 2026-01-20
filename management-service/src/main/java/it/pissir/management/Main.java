package it.pissir.management;

//import it.pissir.management.mqtt;
import mqtt.IngressoManualeListener;
import mqtt.IngressoTelepassListener;
import mqtt.UscitaManualePaidListener;
import mqtt.UscitaManualeRequestListener;
import mqtt.UscitaTelepassListener;
import persistence.Database;
import rest.RestApi;

import org.eclipse.paho.client.mqttv3.*;

public class Main {

    public static void main(String[] args) throws Exception {

        String brokerUrl = System.getProperty("broker", "tcp://localhost:1883");
        String clientId = "management-service";
        
        

        MqttClient client = new MqttClient(brokerUrl, clientId);

        MqttConnectOptions opts = new MqttConnectOptions();
        opts.setCleanSession(true);
        opts.setAutomaticReconnect(true);

        client.connect(opts);

        System.out.println("[MANAGEMENT] Connesso al broker " + brokerUrl);

        String topic = "pissir/ingresso/manuale/+/enter";
        client.subscribe(topic, new IngressoManualeListener());

        System.out.println("[MANAGEMENT] In ascolto su " + topic);
        
        
     // richiesta uscita manuale
        client.subscribe(
            "pissir/uscita/manuale/+/request",
            new UscitaManualeRequestListener(client)
        );

        // pagamento uscita manuale
        client.subscribe(
            "pissir/uscita/manuale/+/paid",
            new UscitaManualePaidListener()
        );
        
     // ========== INGRESSO TELEPASS ========== ✅ NUOVO!
        client.subscribe(
            "pissir/ingresso/telepass/+/enter",
            new IngressoTelepassListener()
        );
        System.out.println("[MANAGEMENT] In ascolto su pissir/ingresso/telepass/+/enter");
        
        
     // ========== USCITA TELEPASS ========== ✅ NUOVO!
        client.subscribe(
            "pissir/uscita/telepass/+/exit",
            new UscitaTelepassListener()
        );
        System.out.println("[MANAGEMENT] In ascolto su pissir/uscita/telepass/+/exit");


        // keep alive
        while (true) {
            Thread.sleep(1000);
        }
    }
}



















