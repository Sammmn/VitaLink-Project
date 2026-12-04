package br.com.vitalink.controller;

import br.com.vitalink.dto.request.AgendaRequestDTO;
import br.com.vitalink.dto.request.AgendaUpdateRequestDTO;
import br.com.vitalink.dto.response.AgendaResponseDTO;
import br.com.vitalink.dto.response.HorariosDisponiveisPorDataDTO;
import br.com.vitalink.security.UsuarioAutenticado;
import br.com.vitalink.service.AgendaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/agendas")
public class AgendaController {

    private final AgendaService agendaService;

    public AgendaController(AgendaService agendaService) {
        this.agendaService = agendaService;
    }

    @GetMapping("/medico/{medicoId}/data/{data}")
    public ResponseEntity<HorariosDisponiveisPorDataDTO> buscarHorariosDisponiveis(
            @PathVariable Long medicoId,
            @PathVariable String data) {

        LocalDate localDate = LocalDate.parse(data);
        return ResponseEntity.ok(agendaService.buscarHorariosDisponiveis(medicoId, localDate));
    }

    @PostMapping
    public ResponseEntity<AgendaResponseDTO> criarAgenda(@RequestBody @Valid AgendaRequestDTO dto,
                                                          @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agendaService.criarAgenda(dto, usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgendaResponseDTO> atualizarAgenda(@PathVariable Long id,
                                                              @RequestBody @Valid AgendaUpdateRequestDTO dto,
                                                              @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return ResponseEntity.ok(agendaService.atualizarAgenda(id, dto, usuario));
    }
}
