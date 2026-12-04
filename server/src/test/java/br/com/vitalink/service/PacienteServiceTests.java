package br.com.vitalink.service;

import br.com.vitalink.dto.request.UsuarioDTO;
import br.com.vitalink.exception.ConflitoException;
import br.com.vitalink.model.Cargo;
import br.com.vitalink.model.Paciente;
import br.com.vitalink.repositories.PacienteRepository;
import br.com.vitalink.repositories.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class PacienteServiceTests {

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PacienteService pacienteService;

    private UsuarioDTO dto;

    @BeforeEach
    void setup() {
        dto = new UsuarioDTO();
        dto.setNome("Paciente Teste");
        dto.setEmail("paciente@teste.com");
        dto.setSenha("SenhaForte123");
        dto.setTelefone("71999990000");
        dto.setCpf(null);
    }

    @Test
    void cadastrarComEmailJaCadastradoDeveLancarConflitoENaoChecarORestoTest() {
        when(usuarioRepository.existsByEmailIgnoreCase("paciente@teste.com")).thenReturn(true);

        ConflitoException ex = assertThrows(ConflitoException.class, () -> pacienteService.cadastrar(dto));

        assertEquals("Email já cadastrado.", ex.getMessage());
        verify(usuarioRepository, never()).existsByCpf(any());
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    void cadastrarComCpfJaCadastradoDeveLancarConflitoTest() {
        dto.setCpf("12345678900");
        when(usuarioRepository.existsByCpf("12345678900")).thenReturn(true);

        ConflitoException ex = assertThrows(ConflitoException.class, () -> pacienteService.cadastrar(dto));

        assertEquals("CPF já cadastrado.", ex.getMessage());
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    void cadastrarComCpfEmBrancoNaoVerificaDuplicidadeTest() {
        dto.setCpf(null);
        when(pacienteRepository.save(any(Paciente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        pacienteService.cadastrar(dto);

        verify(usuarioRepository, never()).existsByCpf(any());
    }

    @Test
    void cadastrarComSucessoDefineCargoPacienteESenhaCodificadaTest() {
        when(passwordEncoder.encode("SenhaForte123")).thenReturn("senha-codificada");
        when(pacienteRepository.save(any(Paciente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<Paciente> captor = ArgumentCaptor.forClass(Paciente.class);

        pacienteService.cadastrar(dto);

        verify(pacienteRepository).save(captor.capture());
        Paciente pacienteSalvo = captor.getValue();

        assertEquals(Cargo.PACIENTE, pacienteSalvo.getCargo());
        assertEquals("senha-codificada", pacienteSalvo.getSenha());
        assertEquals("paciente@teste.com", pacienteSalvo.getEmail());
    }
}
