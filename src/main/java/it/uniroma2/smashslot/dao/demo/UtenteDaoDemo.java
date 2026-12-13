package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.Utente;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class UtenteDaoDemo implements UtenteDao {
    private final Map<String, Utente> utenti = new LinkedHashMap<>();

    public UtenteDaoDemo() {
        salva(new Utente("mike@example.com", "1234", "mike", Ruolo.CLIENTE));
        salva(new Utente("test@example.com", "5678", "test", Ruolo.CUOCO));
        salva(new Utente("admin@example.com", "9101", "admin", Ruolo.GESTORE));
    }

    @Override
    public Optional<Utente> trovaPerEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email mancante");
        }
        return Optional.ofNullable(utenti.get(email));
    }

    @Override
    public void salva(Utente utente) {
        if (utente == null) {
            throw new IllegalArgumentException("Utente mancante");
        }
        if (utenti.containsKey(utente.getEmail())) {
            throw new IllegalStateException("Utente già presente: " + utente.getEmail());
        }
        utenti.put(utente.getEmail(), utente);
    }
}
