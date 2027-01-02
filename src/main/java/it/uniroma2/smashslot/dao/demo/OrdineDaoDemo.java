package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.dao.memoria.OrdineDaoMemoria;
import it.uniroma2.smashslot.model.Ordine;
import it.uniroma2.smashslot.model.Voucher;

import java.util.List;
import java.util.Optional;

public final class OrdineDaoDemo extends OrdineDaoMemoria {
    private final VoucherDao voucherDao;

    public OrdineDaoDemo(VoucherDao voucherDao) {
        if (voucherDao == null) {
            throw new IllegalArgumentException("VoucherDao mancante");
        }
        this.voucherDao = voucherDao;
    }

    @Override
    protected int ultimoNumeroSalvato() {
        return 0;
    }

    @Override
    protected Optional<Ordine> carica(int numero) {
        return Optional.empty();
    }

    @Override
    protected List<Integer> caricaNumeriNonPronti() {
        return List.of();
    }

    // l'ordine resta in memoria, ma il voucher usato lo salva il suo DAO, che può scrivere su file
    @Override
    protected void inserisci(Ordine ordine) {
        Voucher voucher = ordine.getVoucher();
        if (voucher != null) {
            voucherDao.aggiorna(voucher);
        }
    }

    @Override
    protected void modifica(Ordine ordine) {
        // basta la memoria
    }
}
