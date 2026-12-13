package it.uniroma2.smashslot.dao.demo;

import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.model.Voucher;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class VoucherDaoDemo implements VoucherDao {
    private final Map<String, Voucher> voucherPerCodice = new LinkedHashMap<>();

    public VoucherDaoDemo() {
        salva(new Voucher("BENVENUTO5", 500, false));
        salva(new Voucher("USATO7", 700, true));
    }

    @Override
    public Optional<Voucher> trovaPerCodice(String codice) {
        if (codice == null) {
            throw new IllegalArgumentException("Codice mancante");
        }
        return Optional.ofNullable(voucherPerCodice.get(codice));
    }

    @Override
    public void salva(Voucher voucher) {
        if (voucher == null) {
            throw new IllegalArgumentException("Voucher mancante");
        }
        if (voucherPerCodice.containsKey(voucher.getCodice())) {
            throw new IllegalStateException("Codice già presente: " + voucher.getCodice());
        }
        voucherPerCodice.put(voucher.getCodice(), voucher);
    }

    @Override
    public void aggiorna(Voucher voucher) {
        if (voucher == null) {
            throw new IllegalArgumentException("Voucher mancante");
        }
        if (!voucherPerCodice.containsKey(voucher.getCodice())) {
            throw new IllegalStateException("Voucher inesistente: " + voucher.getCodice());
        }
        voucherPerCodice.put(voucher.getCodice(), voucher);
    }
}
