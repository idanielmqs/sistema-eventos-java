package app;

import domain.Categoria;
import domain.Evento;
import domain.Usuario;
import infra.EventoRepositorio;
import service.GerenciadorEventos;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String CAMINHO_ARQUIVO = "events.data";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Sistema de Eventos (Console) ===");

        // 1) Cadastro do usuário (mín. 3 atributos)
        System.out.print("Seu nome: ");
        String nome = sc.nextLine();
        System.out.print("Seu e-mail: ");
        String email = sc.nextLine();
        System.out.print("Seu telefone: ");
        String telefone = sc.nextLine();
        Usuario usuario = new Usuario(nome, email, telefone);

        // 2) Carregar eventos do arquivo ao iniciar
        EventoRepositorio repo = new EventoRepositorio(CAMINHO_ARQUIVO);
        GerenciadorEventos svc = new GerenciadorEventos();
        List<Evento> carregados = repo.carregar();
        svc.carregarEventos(carregados);
        System.out.println("Eventos carregados: " + carregados.size());

        int op;
        do {
            menu();
            op = lerInt(sc, "Opção: ");
            switch (op) {
                case 1 -> cadastrarEvento(sc, svc, repo);
                case 2 -> listarTodos(svc);
                case 3 -> confirmarPresenca(sc, svc, usuario);
                case 4 -> cancelarPresenca(sc, svc, usuario);
                case 5 -> verMeusEventos(svc, usuario);
                case 6 -> listarOcorrendoAgora(svc);
                case 7 -> listarPassados(svc);
                case 0 -> {
                    System.out.println("Salvando e saindo...");
                    repo.salvar(svc.listarOrdenado());
                }
                default -> System.out.println("Opção inválida.");
            }
        } while (op != 0);

        sc.close();
    }

    private static void menu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1) Cadastrar evento");
        System.out.println("2) Listar todos os eventos (ordenados por horário)");
        System.out.println("3) Confirmar presença em um evento");
        System.out.println("4) Cancelar presença");
        System.out.println("5) Ver meus eventos confirmados");
        System.out.println("6) Ver eventos ocorrendo AGORA");
        System.out.println("7) Ver eventos que já aconteceram");
        System.out.println("0) Sair");
    }

    private static void cadastrarEvento(Scanner sc, GerenciadorEventos svc, EventoRepositorio repo) {
        System.out.println("\n=== Novo Evento ===");
        System.out.print("Nome: ");
        String nome = sc.nextLine();
        System.out.print("Endereço: ");
        String endereco = sc.nextLine();
        Categoria.imprimirMenu();
        int opcCat = lerInt(sc, "Escolha a categoria: ");
        var categoria = Categoria.fromInt(opcCat);
        System.out.print("Horário (dd/MM/yyyy HH:mm): ");
        LocalDateTime horario;
        try {
            String texto = sc.nextLine();
            horario = LocalDateTime.parse(texto, Evento.FMT);
        } catch (DateTimeParseException e) {
            System.out.println("Formato inválido. Tente novamente.");
            return;
        }
        System.out.print("Descrição: ");
        String desc = sc.nextLine();

        Evento ev = new Evento(nome, endereco, categoria, horario, desc);
        svc.adicionar(ev);
        repo.salvar(svc.listarOrdenado()); // salva logo após cadastrar
        System.out.println("Evento cadastrado! ID: " + ev.getId());
    }

    private static void listarTodos(GerenciadorEventos svc) {
        System.out.println("\n=== Eventos (ordenados) ===");
        var agora = LocalDateTime.now();
        for (var e : svc.listarOrdenado()) {
            var inicio = e.getHorario();
            var fim = e.getHorario().plusHours(2);
            String status = inicio.isAfter(agora) ? "FUTURO"
                    : (agora.isBefore(fim) ? "AGORA" : "PASSOU");
            System.out.println(e + "  [" + status + "]");
        }
    }

    private static void confirmarPresenca(Scanner sc, GerenciadorEventos svc, Usuario u) {
        listarTodos(svc);
        System.out.print("Digite o ID (completo) do evento para confirmar: ");
        String id = sc.nextLine().trim();
        svc.encontrarPorId(id).ifPresentOrElse(e -> {
            svc.confirmarPresenca(id, u);
            System.out.println("Presença confirmada em: " + e.getNome());
        }, () -> System.out.println("Evento não encontrado."));
    }

    private static void cancelarPresenca(Scanner sc, GerenciadorEventos svc, Usuario u) {
        verMeusEventos(svc, u);
        System.out.print("Digite o ID (completo) do evento para cancelar: ");
        String id = sc.nextLine().trim();
        svc.encontrarPorId(id).ifPresentOrElse(e -> {
            svc.cancelarPresenca(id, u);
            System.out.println("Presença cancelada em: " + e.getNome());
        }, () -> System.out.println("Evento não encontrado."));
    }

    private static void verMeusEventos(GerenciadorEventos svc, Usuario u) {
        System.out.println("\n=== Meus Eventos ===");
        var meus = svc.meusEventos(u);
        if (meus.isEmpty()) {
            System.out.println("Você ainda não confirmou nenhum evento.");
            return;
        }
        meus.forEach(System.out::println);
    }

    private static void listarOcorrendoAgora(GerenciadorEventos svc) {
        System.out.println("\n=== Ocorrendo AGORA ===");
        var agora = svc.eventosOcorrendoAgora();
        if (agora.isEmpty()) {
            System.out.println("Nenhum evento ocorrendo agora.");
        } else {
            agora.forEach(System.out::println);
        }
    }

    private static void listarPassados(GerenciadorEventos svc) {
        System.out.println("\n=== Já ocorreram ===");
        var passados = svc.eventosDoPassado();
        if (passados.isEmpty()) {
            System.out.println("Nenhum evento passado.");
        } else {
            passados.forEach(System.out::println);
        }
    }

    private static int lerInt(Scanner sc, String label) {
        System.out.print(label);
        while (!sc.hasNextInt()) {
            System.out.print("Digite um número: ");
            sc.next();
        }
        int v = sc.nextInt();
        sc.nextLine(); // consumir quebra de linha
        return v;
    }
}
