package pissir.payment;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String DB_PATH =
            "jdbc:sqlite:src/main/resources/pissir.db";

    private Connection connection;

    public Database() {
        try {
            connection = DriverManager.getConnection(DB_PATH);

            // Abilita le foreign key in SQLite
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            System.out.println("✅ Connessione a SQLite riuscita");

        } catch (Exception e) {
            System.err.println("❌ Errore connessione DB");
            e.printStackTrace();
        }
    }

    public void testCaselli() {
        String sql = "SELECT id, nome FROM Caselli";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("📋 Caselli presenti nel DB:");

            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");

                System.out.println("- " + id + " | " + nome);
            }

        } catch (Exception e) {
            System.err.println("❌ Errore query Caselli");
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            if (connection != null) {
                connection.close();
                System.out.println("🔒 Connessione DB chiusa");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    //Transiti manuali
    public List<Transito> getTransitiAttivi() {

        List<Transito> transiti = new ArrayList<>();

        String sql = """
            SELECT targa, casello_ingresso, ingresso_ts
            FROM transiti
            WHERE casello_uscita IS NULL
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Transito t = new Transito(
                    rs.getString("targa"),
                    rs.getInt("casello_ingresso"),
                    LocalDateTime.parse(rs.getString("ingresso_ts"))
                );
                transiti.add(t);
            }

        } catch (Exception e) {
            System.err.println("❌ Errore lettura transiti attivi");
            e.printStackTrace();
        }

        return transiti;
    }

    
    public List<Transito> getTransitiConclusi() {

        List<Transito> transiti = new ArrayList<>();

        String sql = """
            SELECT targa, casello_ingresso, ingresso_ts,
                   casello_uscita, uscita_ts, pedaggio
            FROM transiti
            WHERE casello_uscita IS NOT NULL
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Transito t = new Transito(
                    rs.getString("targa"),
                    rs.getInt("casello_ingresso"),
                    LocalDateTime.parse(rs.getString("ingresso_ts"))
                );

                t.registraUscita(
                    rs.getInt("casello_uscita"),
                    LocalDateTime.parse(rs.getString("uscita_ts")),
                    rs.getDouble("pedaggio")
                );

                transiti.add(t);
            }

        } catch (Exception e) {
            System.err.println("❌ Errore lettura transiti conclusi");
            e.printStackTrace();
        }

        return transiti;
    }

    
    
    //ingressi 
    
    public void registraIngresso(String targa, int caselloIngresso) {

        String checkSql = "SELECT targa FROM transiti WHERE targa = ?";

        try (PreparedStatement check = connection.prepareStatement(checkSql)) {

            check.setString(1, targa);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                System.out.println("⚠️ Veicolo già presente nel circuito: " + targa);
                return;
            }

            String insertSql = """
                INSERT INTO transiti (targa, casello_ingresso, ingresso_ts)
                VALUES (?, ?, ?)
            """;

            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {

                ps.setString(1, targa);
                ps.setInt(2, caselloIngresso);
                ps.setString(3, LocalDateTime.now().toString());

                ps.executeUpdate();

                System.out.println("🚗 Ingresso registrato: " + targa +
                        " @ casello " + caselloIngresso);
            }

        } catch (Exception e) {
            System.err.println("❌ Errore registrazione ingresso");
            e.printStackTrace();
        }
    }

    
    //uscita 
    public void registraUscita(String targa, int caselloUscita) {

        // 1. Recupero casello di ingresso
        String selectSql = """
            SELECT casello_ingresso
            FROM transiti
            WHERE targa = ?
        """;

        try (PreparedStatement psSelect = connection.prepareStatement(selectSql)) {

            psSelect.setString(1, targa);
            ResultSet rs = psSelect.executeQuery();

            if (!rs.next()) {
                System.err.println("❌ Nessun transito aperto per " + targa);
                return;
            }

            int caselloIngresso = rs.getInt("casello_ingresso");

            // 2. Calcolo pedaggio
            double pedaggio = getTariffa(caselloIngresso, caselloUscita);

            if (pedaggio < 0) {
                System.err.println("❌ Tariffa non trovata");
                return;
            }

            // 3. Update transito
            String updateSql = """
                UPDATE transiti
                SET casello_uscita = ?,
                    uscita_ts = ?,
                    pedaggio = ?
                WHERE targa = ?
            """;

            try (PreparedStatement psUpdate = connection.prepareStatement(updateSql)) {

                psUpdate.setInt(1, caselloUscita);
                psUpdate.setString(2, LocalDateTime.now().toString());
                psUpdate.setDouble(3, pedaggio);
                psUpdate.setString(4, targa);

                psUpdate.executeUpdate();

                System.out.println("🏁 Uscita registrata: " + targa +
                        " → pedaggio €" + pedaggio);
            }

        } catch (Exception e) {
            System.err.println("❌ Errore registrazione uscita");
            e.printStackTrace();
        }
    }
    
    //transiti Telepass
    public void registraIngressoTelepass(String targa, int caselloIngresso) {

        String checkSql = "SELECT targa FROM transiti WHERE targa = ?";

        try (PreparedStatement check = connection.prepareStatement(checkSql)) {

            check.setString(1, targa);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                System.out.println("⚠️ Veicolo già presente nel circuito: " + targa);
                return;
            }

            String insertSql = """
                INSERT INTO transiti (targa, casello_ingresso, ingresso_ts, telepass)
                VALUES (?, ?, ?, 1)
            """;

            try (PreparedStatement ps = connection.prepareStatement(insertSql)) {

                ps.setString(1, targa);
                ps.setInt(2, caselloIngresso);
                ps.setString(3, LocalDateTime.now().toString());

                ps.executeUpdate();

                System.out.println("📡 Ingresso TELEPASS: " + targa +
                        " @ casello " + caselloIngresso);
            }

        } catch (Exception e) {
            System.err.println("❌ Errore ingresso telepass");
            e.printStackTrace();
        }
    }

    
    public void registraUscitaTelepass(String targa, int caselloUscita) {

        String selectSql = """
            SELECT casello_ingresso
            FROM transiti
            WHERE targa = ? AND telepass = 1
        """;

        try (PreparedStatement psSelect = connection.prepareStatement(selectSql)) {

            psSelect.setString(1, targa);
            ResultSet rs = psSelect.executeQuery();

            if (!rs.next()) {
                System.err.println("❌ Nessun transito telepass aperto per " + targa);
                return;
            }

            int caselloIngresso = rs.getInt("casello_ingresso");
            double pedaggio = getTariffa(caselloIngresso, caselloUscita);

            String updateSql = """
                UPDATE transiti
                SET casello_uscita = ?,
                    uscita_ts = ?,
                    pedaggio = ?
                WHERE targa = ?
            """;

            try (PreparedStatement psUpdate = connection.prepareStatement(updateSql)) {

                psUpdate.setInt(1, caselloUscita);
                psUpdate.setString(2, LocalDateTime.now().toString());
                psUpdate.setDouble(3, pedaggio);
                psUpdate.setString(4, targa);

                psUpdate.executeUpdate();

                System.out.println("📡 Uscita TELEPASS: " + targa +
                        " → pedaggio €" + pedaggio + " (da riscuotere)");
            }

        } catch (Exception e) {
            System.err.println("❌ Errore uscita telepass");
            e.printStackTrace();
        }
    }
    
    public List<Transito> getTransitiTelepassDaPagare() {

        List<Transito> transiti = new ArrayList<>();

        String sql = """
            SELECT targa, casello_ingresso, ingresso_ts,
                   casello_uscita, uscita_ts, pedaggio
            FROM transiti
            WHERE telepass = 1 AND casello_uscita IS NOT NULL
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Transito t = new Transito(
                    rs.getString("targa"),
                    rs.getInt("casello_ingresso"),
                    LocalDateTime.parse(rs.getString("ingresso_ts"))
                );

                t.registraUscita(
                    rs.getInt("casello_uscita"),
                    LocalDateTime.parse(rs.getString("uscita_ts")),
                    rs.getDouble("pedaggio")
                );

                transiti.add(t);
            }

        } catch (Exception e) {
            System.err.println("❌ Errore lettura telepass da pagare");
            e.printStackTrace();
        }

        return transiti;
    }
    // per calcellare un transito pagato col telepass non serve per ora vediamo poi 
    public void riscuotiTelepass(String targa) {

        String sql = "DELETE FROM transiti WHERE targa = ? AND telepass = 1";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, targa);
            ps.executeUpdate();

            System.out.println("💳 Telepass riscosso per " + targa);

        } catch (Exception e) {
            System.err.println("❌ Errore riscossione telepass");
            e.printStackTrace();
        }
    }



    //tariffa
    
    public List<Tariffa> getTariffe() {

        List<Tariffa> tariffe = new ArrayList<>();

        String sql = "SELECT da_casello, a_casello, costo FROM tariffe";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tariffe.add(new Tariffa(
                    rs.getInt("da_casello"),
                    rs.getInt("a_casello"),
                    rs.getDouble("costo")
                ));
            }

        } catch (Exception e) {
            System.err.println("❌ Errore lettura tariffe");
            e.printStackTrace();
        }

        return tariffe;
    }

    
    public double getTariffa(int daCasello, int aCasello) {

        String sql = """
            SELECT costo
            FROM tariffe
            WHERE da_casello = ? AND a_casello = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, daCasello);
            ps.setInt(2, aCasello);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getDouble("costo");
            }

        } catch (Exception e) {
            System.err.println("❌ Errore lettura tariffa");
            e.printStackTrace();
        }

        return -1; // tariffa non trovata
    }
    
    public Tariffa addOrUpdateTariffa(int daCasello, int aCasello, double costo) {

        String sql = """
            INSERT INTO tariffe (da_casello, a_casello, costo)
            VALUES (?, ?, ?)
            ON CONFLICT(da_casello, a_casello)
            DO UPDATE SET costo = excluded.costo
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, daCasello);
            ps.setInt(2, aCasello);
            ps.setDouble(3, costo);

            ps.executeUpdate();

            System.out.println("💰 Tariffa salvata: " +
                    daCasello + " → " + aCasello + " = €" + costo);

            return new Tariffa(daCasello, aCasello, costo);

        } catch (Exception e) {
            System.err.println("❌ Errore inserimento/aggiornamento tariffa");
            e.printStackTrace();
        }

        return null;
    }

    
    //Caselli 
    public List<Casello> getCaselli() {

        List<Casello> caselli = new ArrayList<>();

        String sql = "SELECT id, nome FROM Caselli";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");

                caselli.add(new Casello(id, nome));
            }

        } catch (Exception e) {
            System.err.println("❌ Errore lettura caselli");
            e.printStackTrace();
        }

        return caselli;
    }

    //casello by ID
    public Casello getCaselloById(int id) {

        String sql = "SELECT id, nome FROM Caselli WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Casello(
                    rs.getInt("id"),
                    rs.getString("nome")
                );
            }

        } catch (Exception e) {
            System.err.println("❌ Errore lettura casello id=" + id);
            e.printStackTrace();
        }

        return null; // casello non trovato
    }

    
    public Casello deleteCaselloById(int id) {

        Casello casello = getCaselloById(id);

        if (casello == null) {
            return null;
        }

        String sql = "DELETE FROM Caselli WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

            System.out.println("🗑️ Casello eliminato: " + casello.getNome());

        } catch (Exception e) {
            System.err.println("❌ Errore eliminazione casello id=" + id);
            e.printStackTrace();
        }

        return casello;
    }
    
    
    public Casello addCasello(String nome) {

        String sql = "INSERT INTO Caselli (nome) VALUES (?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nome);
            ps.executeUpdate();

            // Recupero ID generato automaticamente
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                System.out.println("➕ Casello aggiunto: " + nome + " (id=" + id + ")");
                return new Casello(id, nome);
            }

        } catch (Exception e) {
            System.err.println("❌ Errore inserimento casello");
            e.printStackTrace();
        }

        return null;
    }

    

}
