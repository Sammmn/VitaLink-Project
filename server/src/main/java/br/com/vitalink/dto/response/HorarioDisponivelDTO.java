package br.com.vitalink.dto.response;

import br.com.vitalink.model.Agenda;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class HorarioDisponivelDTO {

    private Long id;
    private String horario;
    private Boolean disponivel;

    public HorarioDisponivelDTO(Agenda agenda) {
        this.id = agenda.getId();
        this.horario = agenda.getHorario().toString();
        this.disponivel = agenda.isDisponivel();
    }
}
