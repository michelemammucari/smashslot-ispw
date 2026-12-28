package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.memoria.VoucherDaoMemoria;
import it.uniroma2.smashslot.model.Voucher;

import java.util.Optional;

public final class VoucherDaoDemo extends VoucherDaoMemoria {
    public VoucherDaoDemo() {
        salva(new Voucher("BENVENUTO5", 500, false));
        salva(new Voucher("USATO7", 700, true));
    }

    @Override
    protected Optional<Voucher> carica(String codice) {
        return Optional.empty();
    }

    @Override
    protected void inserisci(Voucher voucher) {
        // Basta la memoria
    }

    @Override
    protected void modifica(Voucher voucher) {
        // Basta la memoria
    }
}
