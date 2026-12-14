package it.uniroma2.smashslot.pagamento;

import it.uniroma2.smashslot.exception.PagamentoRifiutatoException;

public interface ServizioPagamento {
    void addebita(int importoCentesimi) throws PagamentoRifiutatoException;
}
