package it.uniroma2.smashslot.dao;

import it.uniroma2.smashslot.model.Ordine;

import java.util.List;
import java.util.Optional;

public interface OrdineDao {
    int prossimoNumero();

    // salva l'ordine e il suo voucher insieme
    // lancia IllegalStateException se l'ordine esiste già
    void salva(Ordine ordine);

    void aggiorna(Ordine ordine);

    List<Ordine> trovaNonPronti();

    Optional<Ordine> trovaPerNumero(int numero);
}
