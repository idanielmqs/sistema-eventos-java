package service;

import domain.Evento;
import domain.Usuario;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class GerenciadorEventos {
    private final List<Evento> eventos = new ArrayList<>();
    // participações por usuário (email -> ids de eventos)
    private final Map<String, Set<String>> participacoes = new HashMap<>();

    public void carregarEventos(List<Evento> carregados) {
        eventos.clear();
        if (carregados != null) eventos.addAll(carregados);
        ordenar();
    }

    public List<Evento> listarOrdenado() {
        ordenar();
        return Collections.unmodifiableList(eventos);
    }

    public void adicionar(Evento e) {
        eventos.add(e);
        ordenar();
    }

    public Optional<Evento> encontrarPorId(String id) {
        return eventos.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    public List<Evento> eventosDoPassado() {
        var agora = LocalDateTime.now();
        return eventos.stream().filter(e -> e.getHorario().isBefore(agora)).collect(Collectors.toList());
    }

    public List<Evento> eventosOcorrendoAgora() {
        var agora = LocalDateTime.now();
        return eventos.stream()
                .filter(e -> {
                    var inicio = e.getHorario();
                    var fim = e.getHorario().plusHours(2); // janela de 2h por simplicidade
                    return (agora.isAfter(inicio) || agora.isEqual(inicio)) && agora.isBefore(fim);
                }).collect(Collectors.toList());
    }

    public List<Evento> eventosFuturos() {
        var agora = LocalDateTime.now();
        return eventos.stream().filter(e -> e.getHorario().isAfter(agora)).collect(Collectors.toList());
    }

    public void confirmarPresenca(String eventId, Usuario u) {
        participacoes.computeIfAbsent(u.getEmail(), k -> new HashSet<>()).add(eventId);
    }

    public void cancelarPresenca(String eventId, Usuario u) {
        participacoes.computeIfAbsent(u.getEmail(), k -> new HashSet<>()).remove(eventId);
    }

    public List<Evento> meusEventos(Usuario u) {
        var ids = participacoes.getOrDefault(u.getEmail(), Set.of());
        return eventos.stream().filter(e -> ids.contains(e.getId())).collect(Collectors.toList());
    }

    private void ordenar() {
        eventos.sort(Comparator.comparing(Evento::getHorario));
    }
}
