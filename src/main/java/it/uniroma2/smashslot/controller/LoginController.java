package it.uniroma2.smashslot.controller;

import it.uniroma2.smashslot.bean.CredenzialiBean;
import it.uniroma2.smashslot.bean.UtenteBean;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.factory.DaoFactory;
import it.uniroma2.smashslot.exception.CredenzialiNonValideException;
import it.uniroma2.smashslot.model.Utente;

public final class LoginController {
    private static final String MESSAGGIO_CREDENZIALI = "Email o password non corretti";

    private final UtenteDao utenteDao;

    public LoginController() {
        this.utenteDao = DaoFactory.getInstance().creaUtenteDao();
    }

    public UtenteBean accedi(CredenzialiBean credenzialiBean) throws CredenzialiNonValideException {
        // Errore di programmazione della view
        if (credenzialiBean == null) {
            throw new IllegalArgumentException("Credenziali mancanti");
        }

        // L'utente esiste?
        Utente utente = utenteDao.trovaPerEmail(credenzialiBean.getEmail())
                .orElseThrow(() -> new CredenzialiNonValideException(MESSAGGIO_CREDENZIALI));

        // La password è giusta?
        if (!utente.verificaPassword(credenzialiBean.getPassword())) {
            throw new CredenzialiNonValideException(MESSAGGIO_CREDENZIALI);
        }

        // model → bean
        return new UtenteBean(utente.getEmail(), utente.getNome(), utente.getRuolo().name());
    }
}

