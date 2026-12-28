package it.uniroma2.smashslot.dao.factory;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.db.CatalogoDaoDb;
import it.uniroma2.smashslot.dao.db.ConnessioneDb;
import it.uniroma2.smashslot.dao.db.UtenteDaoDb;
import it.uniroma2.smashslot.dao.db.VoucherDaoDb;
import it.uniroma2.smashslot.dao.demo.OrdineDaoDemo;
import it.uniroma2.smashslot.exception.PersistenzaException;

import java.sql.SQLException;

public final class DbDaoFactory extends DaoFactory {
    private final UtenteDao utenteDao = new UtenteDaoDb();
    private final CatalogoDao catalogoDao = new CatalogoDaoDb();
    private final VoucherDao voucherDao = new VoucherDaoDb();

    // provvisorio: gli ordini restano in memoria, il DAO su database arriva dopo
    private final OrdineDao ordineDao = new OrdineDaoDemo();

    DbDaoFactory() {
        verificaConnessione();
    }

    @Override
    public UtenteDao creaUtenteDao() {
        return utenteDao;
    }

    @Override
    public CatalogoDao creaCatalogoDao() {
        return catalogoDao;
    }

    @Override
    public VoucherDao creaVoucherDao() {
        return voucherDao;
    }

    @Override
    public OrdineDao creaOrdineDao() {
        return ordineDao;
    }

    // se il database non risponde lo scopro all'avvio, non a metà di un ordine
    private static void verificaConnessione() {
        try {
            ConnessioneDb.getInstance().getConnessione();
        } catch (SQLException e) {
            throw new PersistenzaException("Database non raggiungibile: controlla che MySQL sia acceso"
                    + " e i dati in config/db.properties", e);
        }
    }
}
