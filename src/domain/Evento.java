package domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;

public class Evento {
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String id;
    private final String nome;
    private final String endereco;
    private final Categoria categoria;
    private final LocalDateTime horario;
    private final String descricao;

    public Evento(String nome, String endereco, Categoria categoria, LocalDateTime horario, String descricao) {
        this(UUID.randomUUID().toString(), nome, endereco, categoria, horario, descricao);
    }

    public Evento(String id, String nome, String endereco, Categoria categoria, LocalDateTime horario, String descricao) {
        if (Objects.requireNonNull(nome).isBlank()) throw new IllegalArgumentException("Nome obrigatório");
        if (Objects.requireNonNull(endereco).isBlank()) throw new IllegalArgumentException("Endereço obrigatório");
        Objects.requireNonNull(categoria);
        Objects.requireNonNull(horario);
        if (Objects.requireNonNull(descricao).isBlank()) throw new IllegalArgumentException("Descrição obrigatória");
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public Categoria getCategoria() { return categoria; }
    public LocalDateTime getHorario() { return horario; }
    public String getDescricao() { return descricao; }

    @Override
    public String toString() {
        return "[%s] %s (%s) - %s @ %s".formatted(
            id, nome, categoria, horario.format(FMT), endereco
        );
    }
}
