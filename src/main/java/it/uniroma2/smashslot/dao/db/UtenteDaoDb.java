package it.uniroma2.smashslot.dao.db;

import it.uniroma2.smashslot.dao.memoria.UtenteDaoMemoria;
import it.uniroma2.smashslot.exception.PersistenzaException;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.Utente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

// Legge e scrive gli utenti nella tabella utente
public final class UtenteDaoDb extends UtenteDaoMemoria {
    private static final String CERCA = "SELECT email, password, nome, ruolo FROM utente WHERE email = ?";
    private static final String INSERISCI = "INSERT INTO utente (email, password, nome, ruolo) VALUES (?, ?, ?, ?)";

    @Override
    protected Optional<Utente> carica(String email) {
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(CERCA)) {
                comando.setString(1, email);
                return leggiUtente(comando);
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Lettura dell'utente non riuscita", e);
        }
    }

    @Override
    protected void inserisci(Utente utente) {
        try {
            Connection connessione = ConnessioneDb.getInstance().getConnessione();
            try (PreparedStatement comando = connessione.prepareStatement(INSERISCI)) {
                comando.setString(1, utente.getEmail());
                comando.setString(2, utente.getPassword());
                comando.setString(3, utente.getNome());
                comando.setString(4, utente.getRuolo().name());
                comando.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenzaException("Salvataggio dell'utente non riuscito", e);
        }
    }

    private static Optional<Utente> leggiUtente(PreparedStatement comando) throws SQLException {
        try (ResultSet righe = comando.executeQuery()) {
            if (!righe.next()) {
                return Optional.empty();
            }
            String email = righe.getString("email");
            String password = righe.getString("password");
            String nome = righe.getString("nome");
            Ruolo ruolo = Ruolo.valueOf(righe.getString("ruolo"));
            return Optional.of(new Utente(email, password, nome, ruolo));
        }
    }
}
