package br.com.vitalink.service;

import br.com.vitalink.dto.request.EspecialidadeDTO;
import br.com.vitalink.dto.response.EspecialidadeResponseDTO;
import br.com.vitalink.exception.ConflitoException;
import br.com.vitalink.model.Especialidade;
import br.com.vitalink.repositories.EspecialidadeRepository;
import br.com.vitalink.repositories.MedicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Antes desta funcionalidade existir, o projeto não tinha nenhuma forma de
 * cadastrar uma especialidade (nem endpoint, nem UI) — o dropdown do
 * formulário de médico ficava sempre vazio. O caso mais importante aqui é o
 * de nome duplicado, a única regra de negócio desse cadastro.
 */
@ExtendWith(MockitoExtension.class)
class EspecialidadeServiceTests {

    @Mock
    private EspecialidadeRepository especialidadeRepository;

    @Mock
    private MedicoRepository medicoRepository;

    @InjectMocks
    private EspecialidadeService especialidadeService;

    private EspecialidadeDTO dto;

    @BeforeEach
    void setup() {
        dto = new EspecialidadeDTO();
        dto.setNome("Cardiologia");
    }

    @Test
    void cadastrarComSucessoTest() {
        when(especialidadeRepository.existsByNomeIgnoreCase("Cardiologia")).thenReturn(false);
        when(especialidadeRepository.save(any(Especialidade.class))).thenAnswer(invocation -> {
            Especialidade especialidade = invocation.getArgument(0);
            especialidade.setId(1L);
            return especialidade;
        });

        EspecialidadeResponseDTO resultado = especialidadeService.cadastrar(dto);

        assertEquals(1L, resultado.getId());
        assertEquals("Cardiologia", resultado.getNome());
        verify(especialidadeRepository).save(any(Especialidade.class));
    }

    @Test
    void cadastrarComNomeJaExistenteDeveLancarConflitoTest() {
        when(especialidadeRepository.existsByNomeIgnoreCase("Cardiologia")).thenReturn(true);

        ConflitoException ex = assertThrows(ConflitoException.class, () -> especialidadeService.cadastrar(dto));

        assertEquals("Especialidade já cadastrada.", ex.getMessage());
        verify(especialidadeRepository, never()).save(any());
    }

    @Test
    void cadastrarRemoveEspacosEmBrancoDasPontasTest() {
        dto.setNome("  Cardiologia  ");
        when(especialidadeRepository.existsByNomeIgnoreCase("Cardiologia")).thenReturn(false);
        when(especialidadeRepository.save(any(Especialidade.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EspecialidadeResponseDTO resultado = especialidadeService.cadastrar(dto);

        assertEquals("Cardiologia", resultado.getNome());
    }
}
