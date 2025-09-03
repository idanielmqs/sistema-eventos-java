package domain;

public class Usuario {
    private final String nome;
    private final String email;
    private final String telefone;

    public Usuario(String nome, String email, String telefone) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("Nome inválido");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email inválido");
        if (telefone == null || telefone.isBlank()) throw new IllegalArgumentException("Telefone inválido");
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }

    @Override
    public String toString() {
        return "%s | %s | %s".formatted(nome, email, telefone);
    }
}
