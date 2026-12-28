package it.uniroma2.smashslot.dao.memoria;


import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.model.Utente;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public abstract class UtenteDaoMemoria implements UtenteDao {
    private final Map<String, Utente> utenti = new LinkedHashMap<>();

    @Override
    public Optional<Utente> trovaPerEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email mancante");
        }
        // già letto: restituisco lo stesso oggetto, non una copia
        Utente giaLetto = utenti.get(email);
        if (giaLetto != null) {
            return Optional.of(giaLetto);
        }
        Optional<Utente> caricato = carica(email);
        if (caricato.isPresent()) {
            utenti.put(email, caricato.get());
        }
        return caricato;
    }

    @Override
    public void salva(Utente utente) {
        if (utente == null) {
            throw new IllegalArgumentException("Utente mancante");
        }
        Optional<Utente> esistente = trovaPerEmail(utente.getEmail());
        if (esistente.isPresent()) {
            throw new IllegalStateException("Utente già presente: " + utente.getEmail());
        }
        // prima la persistenza: se fallisce, la memoria resta com'era
        inserisci(utente);
        utenti.put(utente.getEmail(), utente);
    }

    // Li riempie ogni tipo di persistenza
    protected abstract Optional<Utente> carica(String email);

    protected abstract void inserisci(Utente utente);
}
