package br.com.vitalink.repositories;

import br.com.vitalink.model.Psicologo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class ProfissionalRepositoryTests {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProfissionalRepository profissionalRepository;

    
    @Test
    void existsByRegistroProfissionalEnxergaEntreSubtiposTest() {
        Psicologo psicologo = new Psicologo();
        psicologo.setNome("Psicologo Teste");
        psicologo.setEmail("psicologo.repo@teste.com");
        psicologo.setSenha("hash-irrelevante");
        psicologo.setRegistroProfissional("CRP-99999");
        entityManager.persistAndFlush(psicologo);

        assertTrue(profissionalRepository.existsByRegistroProfissional("CRP-99999"));
    }
}
