package it.uniroma2.smashslot.dao.db;

import it.uniroma2.smashslot.configurazione.Configurazione;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Singleton: custodisce l'unica connessione al database, che tutti i DAO condividono.
// I DAO la chiedono qui e non la chiudono mai: la chiude il programma quando finisce
public class ConnessioneDb {
    private static ConnessioneDb instance;
    private Connection connessione;

    private ConnessioneDb() {
        // l'istanza si ottiene con getInstance()
    }

    public static synchronized ConnessioneDb getInstance() {
        if (instance == null) {
            instance = new ConnessioneDb();
        }
        return instance;
    }

    // apre la connessione solo la prima volta, o se era stata chiusa
    public synchronized Connection getConnessione() throws SQLException {
        if (connessione == null || connessione.isClosed()) {
            connessione = apri();
        }
        return connessione;
    }

    public synchronized void chiudi() throws SQLException {
        if (connessione != null) {
            connessione.close();
            connessione = null;
        }
    }

    private static Connection apri() throws SQLException {
        String url = Configurazione.leggiDatoDb("db.url");
        String utente = Configurazione.leggiDatoDb("db.utente");
        String password = Configurazione.leggiDatoDb("db.password");
        return DriverManager.getConnection(url, utente, password);
    }
}
