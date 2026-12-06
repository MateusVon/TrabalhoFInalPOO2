package agenda;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record Compromisso(int codigo, String descricao, LocalDate data,
                         LocalTime horario, String contato, String telefone,
                         String situacao) {
    public boolean atrasado() {
        return situacao.equals("Pendente") && LocalDateTime.of(data, horario).isBefore(LocalDateTime.now());
    }
}
