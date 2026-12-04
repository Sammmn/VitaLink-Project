package br.com.vitalink.service;

import br.com.vitalink.dto.request.AdministradorDTO;
import br.com.vitalink.exception.ConflitoException;
import br.com.vitalink.model.Administrador;
import br.com.vitalink.model.Cargo;
import br.com.vitalink.repositories.AdministradorRepository;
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
class AdministradorServiceTests {

    @Mock
    private AdministradorRepository repository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdministradorService administradorService;

    private AdministradorDTO dto;

    @BeforeEach
    void setup() {
        dto = new AdministradorDTO();
        dto.setNome("Admin Teste");
        dto.setEmail("admin@teste.com");
        dto.setSenha("SenhaForte123");
        dto.setTelefone("71999990000");
        dto.setCpf(null);
        dto.setNivelAcesso("GERAL");
    }

    @Test
    void cadastrarComEmailJaCadastradoDeveLancarConflitoENaoChecarORestoTest() {
        when(usuarioRepository.existsByEmailIgnoreCase("admin@teste.com")).thenReturn(true);

        ConflitoException ex = assertThrows(ConflitoException.class, () -> administradorService.cadastrar(dto));

        assertEquals("Email já cadastrado", ex.getMessage());
        verify(usuarioRepository, never()).existsByCpf(any());
        verify(repository, never()).save(any());
    }

    @Test
    void cadastrarComCpfJaCadastradoDeveLancarConflitoTest() {
        dto.setCpf("12345678900");
        when(usuarioRepository.existsByCpf("12345678900")).thenReturn(true);

        ConflitoException ex = assertThrows(ConflitoException.class, () -> administradorService.cadastrar(dto));

        assertEquals("CPF já cadastrado", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void cadastrarComCpfEmBrancoNaoVerificaDuplicidadeTest() {
        dto.setCpf(null);
        when(repository.save(any(Administrador.class))).thenAnswer(invocation -> invocation.getArgument(0));

        administradorService.cadastrar(dto);

        verify(usuarioRepository, never()).existsByCpf(any());
    }

    @Test
    void cadastrarComSucessoDefineCargoAdminESenhaCodificadaTest() {
        when(passwordEncoder.encode("SenhaForte123")).thenReturn("senha-codificada");
        when(repository.save(any(Administrador.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ArgumentCaptor<Administrador> captor = ArgumentCaptor.forClass(Administrador.class);

        administradorService.cadastrar(dto);

        verify(repository).save(captor.capture());
        Administrador administradorSalvo = captor.getValue();

        assertEquals(Cargo.ADMIN, administradorSalvo.getCargo());
        assertEquals("senha-codificada", administradorSalvo.getSenha());
        assertEquals("admin@teste.com", administradorSalvo.getEmail());
        assertEquals("GERAL", administradorSalvo.getNivelAcesso());
    }
}
