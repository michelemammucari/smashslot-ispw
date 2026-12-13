package it.uniroma2.smashslot.bean;

public final class UtenteBean {
    private final String email;
    private final String nome;
    private final String ruolo;

    public UtenteBean(String email, String nome, String ruolo) {
        this.email = email;
        this.nome = nome;
        this.ruolo = ruolo;
    }

    public String getEmail() {
        return email;
    }

    public String getNome() {
        return nome;
    }

    public String getRuolo() {
        return ruolo;
    }
}
