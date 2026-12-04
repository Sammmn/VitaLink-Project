package br.com.vitalink.repositories;

import br.com.vitalink.model.Especialidade;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class EspecialidadeRepositoryTests {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EspecialidadeRepository especialidadeRepository;

    @Test
    void existsByNomeIgnoreCaseRetornaTrueIgnorandoCaixaTest() {
        Especialidade especialidade = new Especialidade();
        especialidade.setNome("Cardiologia");
        entityManager.persistAndFlush(especialidade);

        assertTrue(especialidadeRepository.existsByNomeIgnoreCase("CARDIOLOGIA"));
    }

    @Test
    void existsByNomeIgnoreCaseRetornaFalseQuandoNaoExisteTest() {
        assertFalse(especialidadeRepository.existsByNomeIgnoreCase("Neurologia"));
    }
}
