package br.com.vitalink.dto.response;

import br.com.vitalink.model.Paciente;

public class PacienteResponseDTO extends UsuarioResponseDTO {

    public PacienteResponseDTO(Paciente paciente) {
        super(paciente);
    }
}