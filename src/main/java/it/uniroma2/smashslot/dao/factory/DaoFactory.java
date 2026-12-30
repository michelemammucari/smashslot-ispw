package it.uniroma2.smashslot.dao.factory;

import it.uniroma2.smashslot.configurazione.Configurazione;
import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;

public abstract class DaoFactory {
    private static final String CHIAVE_PERSISTENZA = "persistenza";
    private static DaoFactory instance;

    protected DaoFactory() {
        // solo per le sottoclassi: l'istanza si ottiene con getInstance()
    }

    public static synchronized DaoFactory getInstance() {
        if (instance == null) {
            TipoPersistenza tipo = Configurazione.leggiScelta(CHIAVE_PERSISTENZA, TipoPersistenza.class);
            instance = switch (tipo) {
                case DEMO -> new DemoDaoFactory();
                case DB -> new DbDaoFactory();
                case FS -> throw new IllegalStateException("Persistenza non ancora disponibile: " + tipo);
            };
        }
        return instance;
    }

    public abstract UtenteDao creaUtenteDao();

    public abstract CatalogoDao creaCatalogoDao();

    public abstract VoucherDao creaVoucherDao();

    public abstract OrdineDao creaOrdineDao();

    // da chiamare quando il programma finisce
    public abstract void chiudi();
}
