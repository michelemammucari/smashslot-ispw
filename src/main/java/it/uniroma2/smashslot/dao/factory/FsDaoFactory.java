package it.uniroma2.smashslot.dao.factory;

import it.uniroma2.smashslot.dao.CatalogoDao;
import it.uniroma2.smashslot.dao.OrdineDao;
import it.uniroma2.smashslot.dao.UtenteDao;
import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.demo.CatalogoDaoDemo;
import it.uniroma2.smashslot.dao.demo.OrdineDaoDemo;
import it.uniroma2.smashslot.dao.demo.UtenteDaoDemo;
import it.uniroma2.smashslot.dao.fs.VoucherDaoFs;

import java.nio.file.Path;

// Su file ci sono solo i voucher: utenti, menù e ordini restano in memoria
public class FsDaoFactory extends DaoFactory {
    private static final Path FILE_VOUCHER = Path.of("dati", "voucher.csv");

    private final UtenteDao utenteDao = new UtenteDaoDemo();
    private final CatalogoDao catalogoDao = new CatalogoDaoDemo();
    private final VoucherDao voucherDao = new VoucherDaoFs(FILE_VOUCHER);
    private final OrdineDao ordineDao = new OrdineDaoDemo(voucherDao);

    FsDaoFactory() {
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
        // ogni lettura e scrittura chiude da sola il suo file
    }
}
