package it.uniroma2.smashslot.dao.factory;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.demo.CatalogoDaoDemo;
import it.uniroma2.smashslot.dao.demo.OrdineDaoDemo;
import it.uniroma2.smashslot.dao.demo.UtenteDaoDemo;
import it.uniroma2.smashslot.dao.demo.VoucherDaoDemo;

public final class DemoDaoFactory extends DaoFactory {
    private final UtenteDao utenteDao = new UtenteDaoDemo();
    private final CatalogoDao catalogoDao = new CatalogoDaoDemo();
    private final VoucherDao voucherDao = new VoucherDaoDemo();
    private final OrdineDao ordineDao = new OrdineDaoDemo(voucherDao);

    DemoDaoFactory() {
        // creata solo da DaoFactory.getInstance()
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

    @Override
    public void chiudi() {
        // in memoria non c'è niente da chiudere
    }
}
