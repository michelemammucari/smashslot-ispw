package it.uniroma2.smashslot.dao;

import it.uniroma2.smashslot.model.Utente;

import java.util.Optional;

public interface UtenteDao {
    Optional<Utente> trovaPerEmail(String email);

    void salva(Utente utente);
}
