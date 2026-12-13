package it.uniroma2.smashslot.dao;

import it.uniroma2.smashslot.model.Voucher;

import java.util.Optional;

public interface VoucherDao {
    Optional<Voucher> trovaPerCodice(String codice);

    void salva(Voucher voucher);

    void aggiorna(Voucher voucher);
}
