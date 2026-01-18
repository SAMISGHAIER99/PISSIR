package it.pissir.management;

//import it.pissir.management.mqtt;
import mqtt.IngressoManualeListener;
import mqtt.UscitaManualePaidListener;
import mqtt.UscitaManualeRequestListener;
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


        // keep alive
        while (true) {
            Thread.sleep(1000);
        }
    }
}



















/*package it.pissir.management
import static spark.Spark.*

import mqtt.IngressoManualeListener
import persistence.Database
import rest.RestApi


public class Main {

    public static void main(String[] args) {
        System.out.println("=== MANAGEMENT SERVICE AVVIATO ===");
        System.out.println("In attesa di messaggi dai dispositivi IoT...");
        Database db = new Database();

        // TEST: ingresso manuale simulato
        //db.registraIngresso("AB123CD", 1);
        
        // TEST USCITA
        //db.registraUscita("AB123CD", 5); // TO
        
        // test reale DB
        //db.testCaselli();
        //Database db = new Database();
        staticFiles.location("/frontend");
        RestApi.start(db);
     // MQTT
        new IngressoManualeListener(db);

        System.out.println("In attesa di REST / MQTT...");
        System.out.println("In attesa di messaggi dai dispositivi IoT...");
    }
}*/
