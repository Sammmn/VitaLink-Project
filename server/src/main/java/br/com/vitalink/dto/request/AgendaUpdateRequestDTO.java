package br.com.vitalink.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class AgendaUpdateRequestDTO {

    @NotNull(message = "A data é obrigatória.")
    private LocalDate data;

    @NotNull(message = "O horário é obrigatório.")
    private LocalTime horario;

    @NotNull(message = "A disponibilidade é obrigatória.")
    private Boolean disponivel;
}
