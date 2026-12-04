package br.com.vitalink.repositories;

import br.com.vitalink.model.Paciente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


@DataJpaTest
class UsuarioRepositoryTests {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private Paciente persistirPaciente(String nome, String email, String cpf) {
        Paciente paciente = new Paciente();
        paciente.setNome(nome);
        paciente.setEmail(email);
        paciente.setCpf(cpf);
        paciente.setSenha("hash-irrelevante");
        return entityManager.persistAndFlush(paciente);
    }

    @Test
    void existsByEmailIgnoreCaseEncontraComCaixaDiferenteTest() {
        persistirPaciente("Ana Teste", "Ana@Teste.com", null);

        assertTrue(usuarioRepository.existsByEmailIgnoreCase("ana@teste.com"));
    }

    @Test
    void existsByEmailIgnoreCaseRetornaFalseQuandoNaoExisteTest() {
        assertFalse(usuarioRepository.existsByEmailIgnoreCase("nao-existe@teste.com"));
    }

    @Test
    void findByEmailIgnoreCaseEncontraRegistroIgnorandoCaixaTest() {
        Paciente salvo = persistirPaciente("Bia Teste", "Bia@Teste.com", null);

        var encontrado = usuarioRepository.findByEmailIgnoreCase("bia@teste.com");

        assertTrue(encontrado.isPresent());
        assertTrue(encontrado.get().getId().equals(salvo.getId()));
    }

    @Test
    void existsByCpfRetornaTrueQuandoExisteTest() {
        persistirPaciente("Caio Teste", "caio@teste.com", "11122233344");

        assertTrue(usuarioRepository.existsByCpf("11122233344"));
    }

    @Test
    void existsByCpfRetornaFalseQuandoNaoExisteTest() {
        assertFalse(usuarioRepository.existsByCpf("00000000000"));
    }
}
