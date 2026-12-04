package br.com.vitalink.controller;

import br.com.vitalink.dto.response.EspecialidadeDTO;
import br.com.vitalink.dto.response.EspecialidadeResponseDTO;
import br.com.vitalink.service.EspecialidadeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/especialidades")
public class EspecialidadeController {

    private final EspecialidadeService especialidadeService;

    public EspecialidadeController(EspecialidadeService especialidadeService) {
        this.especialidadeService = especialidadeService;
    }

    @GetMapping
    public ResponseEntity<List<EspecialidadeDTO>> listarEspecialidades() {
        return ResponseEntity.ok(especialidadeService.listarEspecialidades());
    }

    /** Protegido (ROLE_ADMIN). Cadastro de novas especialidades médicas. */
    @PostMapping
    public ResponseEntity<EspecialidadeResponseDTO> cadastrar(@Valid @RequestBody br.com.vitalink.dto.request.EspecialidadeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(especialidadeService.cadastrar(dto));
    }
}