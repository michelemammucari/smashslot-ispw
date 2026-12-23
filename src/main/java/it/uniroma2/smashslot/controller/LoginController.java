package it.uniroma2.smashslot.controller;

import it.uniroma2.smashslot.bean.CredenzialiBean;
import it.uniroma2.smashslot.bean.UtenteBean;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.factory.DaoFactory;
import it.uniroma2.smashslot.exception.CredenzialiNonValideException;
import it.uniroma2.smashslot.model.Utente;

import java.util.Optional;

public final class LoginController {
    private static final String MESSAGGIO_CREDENZIALI = "Email o password non corretti";

    private final UtenteDao utenteDao;

    public LoginController() {
        this.utenteDao = DaoFactory.getInstance().creaUtenteDao();
    }

    public UtenteBean accedi(CredenzialiBean credenziali) throws CredenzialiNonValideException {
        // Errore di programmazione della view
        if (credenziali == null) {
            throw new IllegalArgumentException("Credenziali mancanti");
        }

        // Controllo utente
        String email = credenziali.getEmail();
        Optional<Utente> risultato = utenteDao.trovaPerEmail(email);
        if (risultato.isEmpty()) {
            throw new CredenzialiNonValideException(MESSAGGIO_CREDENZIALI);
        }
        Utente utente = risultato.get();

        // Controllo password
        String passwordInserita = credenziali.getPassword();
        boolean passwordCorretta = utente.verificaPassword(passwordInserita);
        if (!passwordCorretta) {
            throw new CredenzialiNonValideException(MESSAGGIO_CREDENZIALI);
        }

        // model → bean
        return new UtenteBean(utente.getEmail(), utente.getNome(), utente.getRuolo().name());
    }
}

