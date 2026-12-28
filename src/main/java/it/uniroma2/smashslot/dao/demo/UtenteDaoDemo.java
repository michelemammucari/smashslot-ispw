package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.memoria.UtenteDaoMemoria;
import it.uniroma2.smashslot.model.Ruolo;
import it.uniroma2.smashslot.model.Utente;

import java.util.Optional;

public final class UtenteDaoDemo extends UtenteDaoMemoria {

    public UtenteDaoDemo() {
        salva(new Utente("mike@example.com", "1234", "mike", Ruolo.CLIENTE));
        salva(new Utente("test@example.com", "5678", "test", Ruolo.CUOCO));
        salva(new Utente("admin@example.com", "9101", "admin", Ruolo.GESTORE));
    }

    @Override
    protected Optional<Utente> carica(String email) {
        return Optional.empty();
    }

    @Override
    protected void inserisci(Utente utente) {
        // basta la memoria
    }
}
