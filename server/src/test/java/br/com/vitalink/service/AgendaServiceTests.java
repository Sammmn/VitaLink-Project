package br.com.vitalink.service;

import br.com.vitalink.dto.request.AgendaRequestDTO;
import br.com.vitalink.dto.request.AgendaUpdateRequestDTO;
import br.com.vitalink.dto.response.AgendaResponseDTO;
import br.com.vitalink.exception.ConflitoException;
import br.com.vitalink.exception.RecursoNaoEncontradoException;
import br.com.vitalink.exception.RegraNegocioException;
import br.com.vitalink.model.Agenda;
import br.com.vitalink.model.Cargo;
import br.com.vitalink.model.Medico;
import br.com.vitalink.repositories.AgendaRepository;
import br.com.vitalink.repositories.ProfissionalRepository;
import br.com.vitalink.security.UsuarioAutenticado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgendaServiceTests {

    @Mock
    private AgendaRepository agendaRepository;

    @Mock
    private ProfissionalRepository profissionalRepository;

    @InjectMocks
    private AgendaService agendaService;

    private Medico medico;
    private UsuarioAutenticado admin;
    private UsuarioAutenticado profissional;
    private UsuarioAutenticado outroProfissional;

    @BeforeEach
    void setup() {
        medico = new Medico();
        medico.setId(1L);
        medico.setNome("Dr. Fixture");
        medico.setEmail("medico.fixture@teste.com");

        admin = new UsuarioAutenticado(9001L, "admin@teste.com", Cargo.ADMIN);
        profissional = new UsuarioAutenticado(1L, "medico@teste.com", Cargo.PROFISSIONAL);
        outroProfissional = new UsuarioAutenticado(2L, "outro@teste.com", Cargo.PROFISSIONAL);
    }

    private AgendaRequestDTO criarRequestValido(Long profissionalId) {
        AgendaRequestDTO dto = new AgendaRequestDTO();
        dto.setProfissionalId(profissionalId);
        dto.setData(LocalDate.now().plusDays(5));
        dto.setHorario(LocalTime.of(9, 0));
        return dto;
    }

    @Test
    void criarAgendaComoAdminUsaProfissionalIdInformadoTest() {
        AgendaRequestDTO dto = criarRequestValido(1L);
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(medico));
        when(agendaRepository.findByProfissionalIdAndDataAndHorario(1L, dto.getData(), dto.getHorario()))
                .thenReturn(Optional.empty());
        when(agendaRepository.save(any(Agenda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AgendaResponseDTO resposta = agendaService.criarAgenda(dto, admin);

        assertEquals(1L, resposta.getProfissionalId());
        assertEquals(dto.getData(), resposta.getData());
        assertEquals(dto.getHorario(), resposta.getHorario());
    }

    @Test
    void criarAgendaComoAdminSemProfissionalIdLancaRegraNegocioTest() {
        AgendaRequestDTO dto = criarRequestValido(null);

        assertThrows(RegraNegocioException.class, () -> agendaService.criarAgenda(dto, admin));
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void criarAgendaComoProfissionalIgnoraProfissionalIdDoCorpoEUsaOProprioIdTest() {
        AgendaRequestDTO dto = criarRequestValido(999L);
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(medico));
        when(agendaRepository.findByProfissionalIdAndDataAndHorario(1L, dto.getData(), dto.getHorario()))
                .thenReturn(Optional.empty());
        when(agendaRepository.save(any(Agenda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AgendaResponseDTO resposta = agendaService.criarAgenda(dto, profissional);

        assertEquals(1L, resposta.getProfissionalId());
        verify(profissionalRepository, never()).findById(999L);
    }

    @Test
    void criarAgendaComDataNoPassadoLancaRegraNegocioTest() {
        AgendaRequestDTO dto = new AgendaRequestDTO();
        dto.setProfissionalId(1L);
        dto.setData(LocalDate.now().minusDays(1));
        dto.setHorario(LocalTime.of(9, 0));

        assertThrows(RegraNegocioException.class, () -> agendaService.criarAgenda(dto, admin));
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void criarAgendaComProfissionalInexistenteLancaRecursoNaoEncontradoTest() {
        AgendaRequestDTO dto = criarRequestValido(1L);
        when(profissionalRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> agendaService.criarAgenda(dto, admin));
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void criarAgendaComHorarioDuplicadoLancaConflitoTest() {
        AgendaRequestDTO dto = criarRequestValido(1L);
        when(profissionalRepository.findById(1L)).thenReturn(Optional.of(medico));
        when(agendaRepository.findByProfissionalIdAndDataAndHorario(1L, dto.getData(), dto.getHorario()))
                .thenReturn(Optional.of(new Agenda()));

        assertThrows(ConflitoException.class, () -> agendaService.criarAgenda(dto, admin));
        verify(agendaRepository, never()).save(any());
    }

    private Agenda agendaExistente() {
        Agenda agenda = new Agenda();
        agenda.setId(10L);
        agenda.setProfissional(medico);
        agenda.setData(LocalDate.now().plusDays(5));
        agenda.setHorario(LocalTime.of(9, 0));
        agenda.setDisponivel(true);
        return agenda;
    }

    private AgendaUpdateRequestDTO updateValido() {
        AgendaUpdateRequestDTO dto = new AgendaUpdateRequestDTO();
        dto.setData(LocalDate.now().plusDays(6));
        dto.setHorario(LocalTime.of(10, 0));
        dto.setDisponivel(false);
        return dto;
    }

    @Test
    void atualizarAgendaComoAdminAtualizaDadosTest() {
        Agenda agenda = agendaExistente();
        AgendaUpdateRequestDTO dto = updateValido();
        when(agendaRepository.findById(10L)).thenReturn(Optional.of(agenda));
        when(agendaRepository.findByProfissionalIdAndDataAndHorario(1L, dto.getData(), dto.getHorario()))
                .thenReturn(Optional.empty());
        when(agendaRepository.save(any(Agenda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AgendaResponseDTO resposta = agendaService.atualizarAgenda(10L, dto, admin);

        assertEquals(dto.getData(), resposta.getData());
        assertEquals(dto.getHorario(), resposta.getHorario());
        assertFalse(resposta.isDisponivel());
    }

    @Test
    void atualizarAgendaComoProfissionalDonoAtualizaDadosTest() {
        Agenda agenda = agendaExistente();
        AgendaUpdateRequestDTO dto = updateValido();
        when(agendaRepository.findById(10L)).thenReturn(Optional.of(agenda));
        when(agendaRepository.findByProfissionalIdAndDataAndHorario(1L, dto.getData(), dto.getHorario()))
                .thenReturn(Optional.empty());
        when(agendaRepository.save(any(Agenda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AgendaResponseDTO resposta = agendaService.atualizarAgenda(10L, dto, profissional);

        assertEquals(dto.getData(), resposta.getData());
    }

    @Test
    void atualizarAgendaComoProfissionalNaoDonoLancaAccessDeniedTest() {
        Agenda agenda = agendaExistente();
        AgendaUpdateRequestDTO dto = updateValido();
        when(agendaRepository.findById(10L)).thenReturn(Optional.of(agenda));

        assertThrows(AccessDeniedException.class, () -> agendaService.atualizarAgenda(10L, dto, outroProfissional));
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void atualizarAgendaInexistenteLancaRecursoNaoEncontradoTest() {
        AgendaUpdateRequestDTO dto = updateValido();
        when(agendaRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> agendaService.atualizarAgenda(10L, dto, admin));
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void atualizarAgendaComDataNoPassadoLancaRegraNegocioTest() {
        Agenda agenda = agendaExistente();
        AgendaUpdateRequestDTO dto = new AgendaUpdateRequestDTO();
        dto.setData(LocalDate.now().minusDays(1));
        dto.setHorario(LocalTime.of(10, 0));
        dto.setDisponivel(true);
        when(agendaRepository.findById(10L)).thenReturn(Optional.of(agenda));

        assertThrows(RegraNegocioException.class, () -> agendaService.atualizarAgenda(10L, dto, admin));
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void atualizarAgendaComHorarioJaOcupadoLancaConflitoTest() {
        Agenda agenda = agendaExistente();
        AgendaUpdateRequestDTO dto = updateValido();
        when(agendaRepository.findById(10L)).thenReturn(Optional.of(agenda));
        when(agendaRepository.findByProfissionalIdAndDataAndHorario(1L, dto.getData(), dto.getHorario()))
                .thenReturn(Optional.of(new Agenda()));

        assertThrows(ConflitoException.class, () -> agendaService.atualizarAgenda(10L, dto, admin));
        verify(agendaRepository, never()).save(any());
    }

    @Test
    void atualizarAgendaSemMudarHorarioNaoVerificaConflitoTest() {
        Agenda agenda = agendaExistente();
        AgendaUpdateRequestDTO dto = new AgendaUpdateRequestDTO();
        dto.setData(agenda.getData());
        dto.setHorario(agenda.getHorario());
        dto.setDisponivel(false);
        when(agendaRepository.findById(10L)).thenReturn(Optional.of(agenda));
        when(agendaRepository.save(any(Agenda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        agendaService.atualizarAgenda(10L, dto, admin);

        verify(agendaRepository, never()).findByProfissionalIdAndDataAndHorario(any(), any(), any());
    }
}
