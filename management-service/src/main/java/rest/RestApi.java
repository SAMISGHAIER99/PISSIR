package rest;

import static spark.Spark.*;

import com.google.gson.Gson;

import it.pissir.management.model.Casello;
import persistence.Database;

public class RestApi {

    private static final Gson gson = new Gson();

    public static void start(Database db) {

        port(9090);

        // -------- HEALTH CHECK --------
        get("/api/health", (req, res) -> {
            res.type("application/json");
            return "{\"status\":\"OK\"}";
        });

        // -------- CASELLI --------
        get("/api/caselli", (req, res) -> {
            res.type("application/json");
            return gson.toJson(db.getCaselli());
        });

        get("/api/caselli/:id", (req, res) -> {
            int id = Integer.parseInt(req.params(":id"));
            Casello c = db.getCaselloById(id);

            if (c == null) {
                res.status(404);
                return "{\"error\":\"Casello non trovato\"}";
            }

            res.type("application/json");
            return gson.toJson(c);
        });
        
     // POST nuovo casello
        post("/api/caselli", (req, res) -> {
            var body = gson.fromJson(req.body(), java.util.Map.class);
            var c = db.addCasello((String) body.get("nome"));

            res.status(201);
            res.type("application/json");
            return gson.toJson(c);
        });

        // DELETE casello
        delete("/api/caselli/:id", (req, res) -> {
            int id = Integer.parseInt(req.params(":id"));
            var c = db.deleteCaselloById(id);

            if (c == null) {
                res.status(404);
                return "{\"error\":\"Casello non trovato\"}";
            }

            res.type("application/json");
            return gson.toJson(c);
        });
        
        //tariffe 
     // GET tutte le tariffe
        get("/api/tariffe", (req, res) -> {
            res.type("application/json");
            return gson.toJson(db.getTariffe());
        });

        // POST inserisci/aggiorna tariffa
        post("/api/tariffe", (req, res) -> {
            var t = gson.fromJson(req.body(), it.pissir.management.model.Tariffa.class);

            var saved = db.addOrUpdateTariffa(
                t.getDaCasello(),
                t.getACasello(),
                t.getCosto()
            );

            res.type("application/json");
            return gson.toJson(saved);
        });

        // qui devo chiare la tariffa tra un casello e un altro .
        
        //transiti 
        // GET transiti attivi
        get("/api/transiti/attivi", (req, res) -> {
            res.type("application/json");
            return gson.toJson(db.getTransitiAttivi());
        });

        // GET transiti conclusi
        get("/api/transiti/conclusi", (req, res) -> {
            res.type("application/json");
            return gson.toJson(db.getTransitiConclusi());
        });
        
     // POST ingresso manuale vecchio 
        /*post("/api/ingresso/manuale", (req, res) -> {
            var body = gson.fromJson(req.body(), java.util.Map.class);

            String targa = (String) body.get("targa");
            int casello = ((Double) body.get("casello")).intValue();

            db.registraIngresso(targa, casello);

            return "{\"status\":\"ingresso manuale registrato\"}";
        });*/
     // POST ingresso manuale nuovo
        post("/api/ingresso/manuale", (req, res) -> {
            var body = gson.fromJson(req.body(), java.util.Map.class);

            String ticketId = (String) body.get("ticket_id");
            String targa = (String) body.get("targa");
            int casello = ((Double) body.get("casello")).intValue();

            db.registraIngresso(ticketId, targa, casello);

            return "{\"status\":\"ingresso manuale registrato\"}";
        });


        // POST uscita manuale
       /* post("/api/uscita/manuale", (req, res) -> {
            var body = gson.fromJson(req.body(), java.util.Map.class);

            String targa = (String) body.get("targa");
            int casello = ((Double) body.get("casello")).intValue();

            db.registraUscita(targa, casello);

            return "{\"status\":\"uscita manuale registrata\"}";
        });*/
        
        //Post ucsita manuale nuova
        post("/api/uscita/manuale", (req, res) -> {
            var body = gson.fromJson(req.body(), java.util.Map.class);

            String ticketId = (String) body.get("ticket_id");
            int casello = ((Double) body.get("casello")).intValue();

             db.registraUscita(ticketId, casello);

             return "{\"status\":\"uscita manuale registrata\"}";
        });

        
     // POST ingresso telepass
        post("/api/ingresso/telepass", (req, res) -> {
            var body = gson.fromJson(req.body(), java.util.Map.class);

            String targa = (String) body.get("targa");
            int casello = ((Double) body.get("casello")).intValue();

            db.registraIngressoTelepass(targa, casello);

            return "{\"status\":\"ingresso telepass registrato\"}";
        });

        // POST uscita telepass
        post("/api/uscita/telepass", (req, res) -> {
            var body = gson.fromJson(req.body(), java.util.Map.class);

            String targa = (String) body.get("targa");
            int casello = ((Double) body.get("casello")).intValue();

            db.registraUscitaTelepass(targa, casello);

            return "{\"status\":\"uscita telepass registrata\"}";
        });

        // GET telepass da riscuotere
        get("/api/telepass/da-pagare", (req, res) -> {
            res.type("application/json");
            return gson.toJson(db.getTransitiTelepassDaPagare());
        });

        // POST riscossione telepass
        post("/api/telepass/riscossione", (req, res) -> {
            var body = gson.fromJson(req.body(), java.util.Map.class);

            db.riscuotiTelepass((String) body.get("targa"));

            return "{\"status\":\"telepass riscosso\"}";
        });



        System.out.println("🌐 REST API avviate su http://localhost:9090");
    }
}
