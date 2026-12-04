package br.com.vitalink.service;

import br.com.vitalink.dto.request.MedicoDTO;
import br.com.vitalink.exception.ConflitoException;
import br.com.vitalink.model.Cargo;
import br.com.vitalink.model.Medico;
import br.com.vitalink.repositories.EspecialidadeRepository;
import br.com.vitalink.repositories.MedicoRepository;
import br.com.vitalink.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicoServiceTests {

    @Mock
    private MedicoRepository medicoRepository;

    @Mock
    private EspecialidadeRepository especialidadeRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private MedicoService medicoService;

    private MedicoDTO dto;

    @BeforeEach
    void setup() {
        dto = new MedicoDTO();
        dto.setNome("Dra. Ana Teste");
        dto.setEmail("ana@teste.com");
        dto.setSenha("SenhaForte123");
        dto.setTelefone("71999990000");
        dto.setCpf(null);
        dto.setRegistroProfissional(null);
        dto.setEspecialidades(null);
    }


    @Test
    void cadastrarSemCrmNaoVerificaDuplicidadeTest() {
        when(medicoRepository.save(any(Medico.class))).thenAnswer(invocation -> invocation.getArgument(0));

        medicoService.cadastrar(dto);

        verify(medicoRepository, never()).existsByRegistroProfissional(any());
    }

    @Test
    void cadastrarComCrmDuplicadoDeveLancarConflitoTest() {
        dto.setRegistroProfissional("CRM-BA 11111");
        when(medicoRepository.existsByRegistroProfissional("CRM-BA 11111")).thenReturn(true);

        ConflitoException ex = assertThrows(ConflitoException.class, () -> medicoService.cadastrar(dto));

        assertEquals("Registro profissional já cadastrado.", ex.getMessage());
        verify(medicoRepository, never()).save(any());
    }

    @Test
    void cadastrarComCrmNaoDuplicadoSalvaNormalmenteTest() {
        dto.setRegistroProfissional("CRM-BA 22222");
        when(medicoRepository.existsByRegistroProfissional("CRM-BA 22222")).thenReturn(false);
        when(medicoRepository.save(any(Medico.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Medico resultado = medicoService.cadastrar(dto);

        assertEquals("CRM-BA 22222", resultado.getRegistroProfissional());
    }

    @Test
    void cadastrarComEmailJaCadastradoDeveLancarConflitoENaoChecarOResto() {
        when(usuarioRepository.existsByEmailIgnoreCase("ana@teste.com")).thenReturn(true);

        ConflitoException ex = assertThrows(ConflitoException.class, () -> medicoService.cadastrar(dto));

        assertEquals("Email já cadastrado.", ex.getMessage());
        verify(usuarioRepository, never()).existsByCpf(any());
        verify(medicoRepository, never()).existsByRegistroProfissional(any());
        verify(medicoRepository, never()).save(any());
    }

    @Test
    void cadastrarComCpfJaCadastradoDeveLancarConflitoTest() {
        dto.setCpf("12345678900");
        when(usuarioRepository.existsByCpf("12345678900")).thenReturn(true);

        ConflitoException ex = assertThrows(ConflitoException.class, () -> medicoService.cadastrar(dto));

        assertEquals("CPF já cadastrado.", ex.getMessage());
        verify(medicoRepository, never()).save(any());
    }

    @Test
    void cadastrarComCpfEmBrancoNaoVerificaDuplicidadeTest() {
        dto.setCpf(null);
        when(medicoRepository.save(any(Medico.class))).thenAnswer(invocation -> invocation.getArgument(0));

        medicoService.cadastrar(dto);

        verify(usuarioRepository, never()).existsByCpf(any());
    }

    @Test
    void cadastrarComSucessoDefineCargoProfissionalESenhaCodificadaTest() {
        when(passwordEncoder.encode("SenhaForte123")).thenReturn("senha-codificada");
        when(medicoRepository.save(any(Medico.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<Medico> captor = ArgumentCaptor.forClass(Medico.class);

        medicoService.cadastrar(dto);

        verify(medicoRepository).save(captor.capture());
        Medico medicoSalvo = captor.getValue();

        assertEquals(Cargo.PROFISSIONAL, medicoSalvo.getCargo());
        assertEquals("senha-codificada", medicoSalvo.getSenha());
        assertEquals("ana@teste.com", medicoSalvo.getEmail());
    }

    @Test
    void cadastrarSemEspecialidadesResultaListaVaziaTest() {
        dto.setEspecialidades(null);
        when(medicoRepository.save(any(Medico.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Medico resultado = medicoService.cadastrar(dto);

        assertTrue(resultado.getEspecialidades().isEmpty());
        verify(especialidadeRepository, never()).findAllById(any());
    }

    @Test
    void cadastrarComEspecialidadesBuscaNoRepositorioTest() {
        dto.setEspecialidades(List.of(1L, 2L));
        when(especialidadeRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of());
        when(medicoRepository.save(any(Medico.class))).thenAnswer(invocation -> invocation.getArgument(0));

        medicoService.cadastrar(dto);

        verify(especialidadeRepository).findAllById(List.of(1L, 2L));
    }
}
