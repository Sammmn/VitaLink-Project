package br.com.vitalink.service;

import br.com.vitalink.dto.request.LoginDTO;
import br.com.vitalink.dto.request.UsuarioDTO;
import br.com.vitalink.dto.response.LoginResponseDTO;
import br.com.vitalink.exception.CredenciaisInvalidasException;
import br.com.vitalink.model.Cargo;
import br.com.vitalink.model.Paciente;
import br.com.vitalink.repositories.UsuarioRepository;
import br.com.vitalink.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class AuthServiceTests {

    private static final String HASH_FALSO = "hash-falso-fixo";

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private PacienteService pacienteService;

    private AuthService authService;

    @BeforeEach
    void setup() {
        when(passwordEncoder.encode(anyString())).thenReturn(HASH_FALSO);
        authService = new AuthService(usuarioRepository, passwordEncoder, jwtService, pacienteService);
    }

    private Paciente novoPaciente(Long id, String nome, String email, String senhaHash) {
        Paciente paciente = new Paciente();
        paciente.setId(id);
        paciente.setNome(nome);
        paciente.setEmail(email);
        paciente.setSenha(senhaHash);
        return paciente;
    }

    @Test
    void loginComSucessoRetornaTokenECargoCorretosTest() {
        Paciente paciente = novoPaciente(1L, "Ana Paciente", "ana@teste.com", "senha-hash");
        LoginDTO dto = new LoginDTO();
        dto.setEmail("ana@teste.com");
        dto.setSenha("SenhaCerta123");

        when(usuarioRepository.findByEmailIgnoreCase("ana@teste.com")).thenReturn(Optional.of(paciente));
        when(passwordEncoder.matches("SenhaCerta123", "senha-hash")).thenReturn(true);
        when(jwtService.gerarToken(1L, "ana@teste.com", Cargo.PACIENTE)).thenReturn("token-valido");
        when(jwtService.getExpiracaoSegundos()).thenReturn(3600L);

        LoginResponseDTO resposta = authService.login(dto);

        assertEquals("token-valido", resposta.token());
        assertEquals(Cargo.PACIENTE, resposta.cargo());
        assertEquals("Ana Paciente", resposta.nome());
        assertEquals("ana@teste.com", resposta.email());
    }

    @Test
    void loginComEmailInexistenteLancaCredenciaisInvalidasTest() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("nao-existe@teste.com");
        dto.setSenha("qualquer123");

        when(usuarioRepository.findByEmailIgnoreCase("nao-existe@teste.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches("qualquer123", HASH_FALSO)).thenReturn(false);

        assertThrows(CredenciaisInvalidasException.class, () -> authService.login(dto));
    }

    @Test
    void loginComSenhaErradaLancaCredenciaisInvalidasTest() {
        Paciente paciente = novoPaciente(2L, "Beto Paciente", "beto@teste.com", "senha-hash");
        LoginDTO dto = new LoginDTO();
        dto.setEmail("beto@teste.com");
        dto.setSenha("SenhaErrada");

        when(usuarioRepository.findByEmailIgnoreCase("beto@teste.com")).thenReturn(Optional.of(paciente));
        when(passwordEncoder.matches("SenhaErrada", "senha-hash")).thenReturn(false);

        assertThrows(CredenciaisInvalidasException.class, () -> authService.login(dto));
    }

    
     // Segurança: mesmo quando o email não existe, o AuthService chama passwordEncoder.matches(), para o tempo
     // de resposta não vazar se o email esta cadastrado ou não.
    @Test
    void loginComEmailInexistenteAindaAssimComparaSenhaComHashFalsoTest() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("fantasma@teste.com");
        dto.setSenha("qualquer123");

        when(usuarioRepository.findByEmailIgnoreCase("fantasma@teste.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(CredenciaisInvalidasException.class, () -> authService.login(dto));

        verify(passwordEncoder).matches("qualquer123", HASH_FALSO);
    }

    @Test
    void loginNormalizaEmailAntesDeBuscarTest() {
        LoginDTO dto = new LoginDTO();
        dto.setEmail("  Ana@Teste.COM  ");
        dto.setSenha("qualquer123");

        when(usuarioRepository.findByEmailIgnoreCase("ana@teste.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(CredenciaisInvalidasException.class, () -> authService.login(dto));

        verify(usuarioRepository).findByEmailIgnoreCase("ana@teste.com");
    }

    @Test
    void registrarPacienteDelegaParaPacienteServiceEMontaRespostaComTokenTest() {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setNome("Novo Paciente");
        dto.setEmail("novo@teste.com");
        dto.setSenha("SenhaForte123");

        Paciente pacienteCadastrado = novoPaciente(5L, "Novo Paciente", "novo@teste.com", "hash-qualquer");

        when(pacienteService.cadastrar(dto)).thenReturn(pacienteCadastrado);
        when(jwtService.gerarToken(5L, "novo@teste.com", Cargo.PACIENTE)).thenReturn("token-registro");
        when(jwtService.getExpiracaoSegundos()).thenReturn(3600L);

        LoginResponseDTO resposta = authService.registrarPaciente(dto);

        assertEquals("token-registro", resposta.token());
        assertEquals(Cargo.PACIENTE, resposta.cargo());
        assertEquals(5L, resposta.id());
        verify(pacienteService).cadastrar(dto);
    }
}
