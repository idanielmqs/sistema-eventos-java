package infra;

import domain.Categoria;
import domain.Evento;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Formato do arquivo events.data (texto):
 * id|nome|endereco|categoria|horario(dd/MM/yyyy HH:mm)|descricao
 * Observação: barras verticais nos campos são escapadas como \\| e quebras de linha como \\n.
 */
public class EventoRepositorio {
    private final File arquivo;

    public EventoRepositorio(String caminho) {
        this.arquivo = new File(caminho);
    }

    public List<Evento> carregar() {
        List<Evento> eventos = new ArrayList<>();
        if (!arquivo.exists()) return eventos;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String ln;
            while ((ln = br.readLine()) != null) {
                if (ln.isBlank()) continue;
                String[] parts = splitLinha(ln);
                String id = parts[0];
                String nome = unescape(parts[1]);
                String endereco = unescape(parts[2]);
                Categoria categoria = Categoria.valueOf(parts[3]);
                LocalDateTime horario = LocalDateTime.parse(parts[4], Evento.FMT);
                String descricao = unescape(parts[5]);
                eventos.add(new Evento(id, nome, endereco, categoria, horario, descricao));
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler events.data: " + e.getMessage());
        }
        return eventos;
    }

    public void salvar(List<Evento> eventos) {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(arquivo, false), StandardCharsets.UTF_8))) {
            for (Evento e : eventos) {
                String linha = String.join("|",
                        e.getId(),
                        escape(e.getNome()),
                        escape(e.getEndereco()),
                        e.getCategoria().name(),
                        e.getHorario().format(Evento.FMT),
                        escape(e.getDescricao())
                );
                bw.write(linha);
                bw.newLine();
            }
        } catch (IOException ex) {
            System.err.println("Erro ao salvar events.data: " + ex.getMessage());
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n");
    }
    private static String unescape(String s) {
        return s.replace("\\n", "\n").replace("\\|", "|").replace("\\\\", "\\");
    }
    private static String[] splitLinha(String ln) {
        // separa por | ignorando os que estão escapados
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean escape = false;
        for (int i = 0; i < ln.length(); i++) {
            char c = ln.charAt(i);
            if (escape) {
                cur.append(c);
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == '|') {
                parts.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }
}
