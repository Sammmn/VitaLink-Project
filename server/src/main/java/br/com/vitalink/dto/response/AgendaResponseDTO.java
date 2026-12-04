package br.com.vitalink.dto.response;

import br.com.vitalink.model.Agenda;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class AgendaResponseDTO {

    private Long id;
    private Long profissionalId;
    private String profissionalNome;
    private LocalDate data;
    private LocalTime horario;
    private boolean disponivel;

    public AgendaResponseDTO(Agenda agenda) {
        this.id = agenda.getId();
        this.profissionalId = agenda.getProfissional().getId();
        this.profissionalNome = agenda.getProfissional().getNome();
        this.data = agenda.getData();
        this.horario = agenda.getHorario();
        this.disponivel = agenda.isDisponivel();
    }
}
