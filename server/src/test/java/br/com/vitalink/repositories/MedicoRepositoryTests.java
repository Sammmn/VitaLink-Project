package br.com.vitalink.repositories;

import br.com.vitalink.model.Especialidade;
import br.com.vitalink.model.Medico;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class MedicoRepositoryTests {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private MedicoRepository medicoRepository;

    private Medico persistirMedico(String email, String cpf, String registroProfissional) {
        Medico medico = new Medico();
        medico.setNome("Medico Teste");
        medico.setEmail(email);
        medico.setCpf(cpf);
        medico.setRegistroProfissional(registroProfissional);
        medico.setSenha("hash-irrelevante");
        return entityManager.persistAndFlush(medico);
    }

    
    @Test
    void existsByEmailNaoIgnoraCaixaTest() {
        persistirMedico("ana@teste.com", null, null);

        assertTrue(medicoRepository.existsByEmail("ana@teste.com"));
        assertFalse(medicoRepository.existsByEmail("ANA@TESTE.COM"));
    }

    @Test
    void existsByCpfRetornaTrueQuandoExisteTest() {
        persistirMedico("medico.cpf@teste.com", "22233344455", null);

        assertTrue(medicoRepository.existsByCpf("22233344455"));
    }

    @Test
    void existsByRegistroProfissionalRetornaTrueQuandoExisteTest() {
        persistirMedico("medico.crm@teste.com", null, "CRM-BA 54321");

        assertTrue(medicoRepository.existsByRegistroProfissional("CRM-BA 54321"));
    }

    @Test
    void findByEspecialidadesIdRetornaApenasMedicosDaquelaEspecialidadeTest() {
        Especialidade cardiologia = entityManager.persistAndFlush(novaEspecialidade("Cardiologia"));
        Especialidade dermatologia = entityManager.persistAndFlush(novaEspecialidade("Dermatologia"));

        Medico medicoCardio = new Medico();
        medicoCardio.setNome("Medico Cardio");
        medicoCardio.setEmail("cardio@teste.com");
        medicoCardio.setSenha("hash-irrelevante");
        medicoCardio.setEspecialidades(List.of(cardiologia));
        entityManager.persistAndFlush(medicoCardio);

        Medico medicoDermato = new Medico();
        medicoDermato.setNome("Medico Dermato");
        medicoDermato.setEmail("dermato@teste.com");
        medicoDermato.setSenha("hash-irrelevante");
        medicoDermato.setEspecialidades(List.of(dermatologia));
        entityManager.persistAndFlush(medicoDermato);

        List<Medico> resultado = medicoRepository.findByEspecialidadesId(cardiologia.getId());

        assertEquals(1, resultado.size());
        assertEquals("cardio@teste.com", resultado.get(0).getEmail());
    }

    @Test
    void findByEspecialidadesIdRetornaListaVaziaQuandoEspecialidadeSemMedicoTest() {
        Especialidade semMedico = entityManager.persistAndFlush(novaEspecialidade("Neurologia"));

        List<Medico> resultado = medicoRepository.findByEspecialidadesId(semMedico.getId());

        assertTrue(resultado.isEmpty());
    }

    private Especialidade novaEspecialidade(String nome) {
        Especialidade especialidade = new Especialidade();
        especialidade.setNome(nome);
        return especialidade;
    }
}
