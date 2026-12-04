package br.com.vitalink.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EspecialidadeDTO {

    @NotBlank(message = "Nome é obrigatório")
    private String nome;
}