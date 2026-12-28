package it.uniroma2.smashslot.dao.memoria;

import it.uniroma2.smashslot.dao.VoucherDao;
import it.uniroma2.smashslot.model.Voucher;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public abstract class VoucherDaoMemoria implements VoucherDao {
    private final Map<String, Voucher> voucherPerCodice = new LinkedHashMap<>();

    @Override
    public Optional<Voucher> trovaPerCodice(String codice) {
        if (codice == null) {
            throw new IllegalArgumentException("Codice mancante");
        }
        // già letto: restituisco lo stesso oggetto, non una copia
        Voucher giaLetto = voucherPerCodice.get(codice);
        if (giaLetto != null) {
            return Optional.of(giaLetto);
        }
        Optional<Voucher> caricato = carica(codice);
        if (caricato.isPresent()) {
            voucherPerCodice.put(codice, caricato.get());
        }
        return caricato;
    }

    @Override
    public void salva(Voucher voucher) {
        if (voucher == null) {
            throw new IllegalArgumentException("Voucher mancante");
        }
        Optional<Voucher> esistente = trovaPerCodice(voucher.getCodice());
        if (esistente.isPresent()) {
            throw new IllegalStateException("Codice già presente: " + voucher.getCodice());
        }
        // prima la persistenza: se fallisce, la memoria resta com'era
        inserisci(voucher);
        voucherPerCodice.put(voucher.getCodice(), voucher);
    }

    @Override
    public void aggiorna(Voucher voucher) {
        if (voucher == null) {
            throw new IllegalArgumentException("Voucher mancante");
        }
        Optional<Voucher> esistente = trovaPerCodice(voucher.getCodice());
        if (esistente.isEmpty()) {
            throw new IllegalStateException("Voucher inesistente: " + voucher.getCodice());
        }
        modifica(voucher);
        voucherPerCodice.put(voucher.getCodice(), voucher);
    }

    // Li riempie ogni tipo di persistenza
    protected abstract Optional<Voucher> carica(String codice);

    protected abstract void inserisci(Voucher voucher);

    protected abstract void modifica(Voucher voucher);
}
