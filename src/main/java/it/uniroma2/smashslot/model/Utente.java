package it.uniroma2.smashslot.model;

public class Utente {
    private final String email;
    private final String password;
    private final String nome;
    private final Ruolo ruolo;

    public Utente(String email, String password, String nome, Ruolo ruolo) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email mancante");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password mancante");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome mancante");
        }
        if (ruolo == null) {
            throw new IllegalArgumentException("Ruolo mancante");
        }
        this.email = email;
        this.password = password;
        this.nome = nome;
        this.ruolo = ruolo;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getNome() {
        return nome;
    }

    public Ruolo getRuolo() {
        return ruolo;
    }

    public boolean verificaPassword(String password) {
        return this.password.equals(password);
    }
}
