package br.com.vitalink.repositories;

import br.com.vitalink.model.Consulta;
import br.com.vitalink.model.Medico;
import br.com.vitalink.model.Paciente;
import br.com.vitalink.model.StatusConsulta;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class ConsultaRepositoryTests {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ConsultaRepository consultaRepository;

    private Medico persistirMedico(String email) {
        Medico medico = new Medico();
        medico.setNome("Medico Consulta");
        medico.setEmail(email);
        medico.setSenha("hash-irrelevante");
        return entityManager.persistAndFlush(medico);
    }

    private Paciente persistirPaciente(String email) {
        Paciente paciente = new Paciente();
        paciente.setNome("Paciente Consulta");
        paciente.setEmail(email);
        paciente.setSenha("hash-irrelevante");
        return entityManager.persistAndFlush(paciente);
    }

    private Consulta novaConsulta(Paciente paciente, Medico medico, LocalDateTime inicio, StatusConsulta status) {
        Consulta consulta = new Consulta();
        consulta.setPaciente(paciente);
        consulta.setProfissional(medico);
        consulta.setInicio(inicio);
        consulta.setFim(inicio.plusMinutes(30));
        consulta.setStatus(status);
        return consulta;
    }

    @Test
    void buscarAgendaPorProfissionalEPeriodoRetornaDentroDoIntervaloOrdenadoPorFimTest() {
        Medico medico = persistirMedico("medico.periodo@teste.com");
        Paciente paciente = persistirPaciente("paciente.periodo@teste.com");

        LocalDateTime dia = LocalDateTime.now().plusDays(10).withHour(0).withMinute(0).withSecond(0).withNano(0);

        Consulta consultaDaTarde = entityManager.persistAndFlush(
                novaConsulta(paciente, medico, dia.withHour(14), StatusConsulta.AGENDADA));
        Consulta consultaDaManha = entityManager.persistAndFlush(
                novaConsulta(paciente, medico, dia.withHour(9), StatusConsulta.AGENDADA));

        List<Consulta> resultado = consultaRepository.buscarAgendaPorProfissionalEPeriodo(
                medico.getId(), dia, dia.withHour(23).withMinute(59).withSecond(59));

        assertEquals(2, resultado.size());
        assertEquals(consultaDaManha.getId(), resultado.get(0).getId());
        assertEquals(consultaDaTarde.getId(), resultado.get(1).getId());
    }

    @Test
    void buscarAgendaPorProfissionalEPeriodoNaoRetornaForaDoIntervaloTest() {
        Medico medico = persistirMedico("medico.foraperiodo@teste.com");
        Paciente paciente = persistirPaciente("paciente.foraperiodo@teste.com");

        LocalDateTime dia = LocalDateTime.now().plusDays(10).withHour(0).withMinute(0).withSecond(0).withNano(0);

        Consulta dentroDoPeriodo = entityManager.persistAndFlush(
                novaConsulta(paciente, medico, dia.withHour(9), StatusConsulta.AGENDADA));
        entityManager.persistAndFlush(
                novaConsulta(paciente, medico, dia.plusDays(1).withHour(9), StatusConsulta.AGENDADA));

        List<Consulta> resultado = consultaRepository.buscarAgendaPorProfissionalEPeriodo(
                medico.getId(), dia, dia.withHour(23).withMinute(59).withSecond(59));

        assertEquals(1, resultado.size());
        assertEquals(dentroDoPeriodo.getId(), resultado.get(0).getId());
    }

    @Test
    void existsByProfissionalIdAndInicioAndStatusNotRetornaTrueQuandoNaoCanceladaTest() {
        Medico medico = persistirMedico("medico.existsprof@teste.com");
        Paciente paciente = persistirPaciente("paciente.existsprof@teste.com");
        LocalDateTime inicio = LocalDateTime.now().plusDays(10).withHour(9).withMinute(0).withSecond(0).withNano(0);

        entityManager.persistAndFlush(novaConsulta(paciente, medico, inicio, StatusConsulta.AGENDADA));

        assertTrue(consultaRepository.existsByProfissionalIdAndInicioAndStatusNot(
                medico.getId(), inicio, StatusConsulta.CANCELADA));
    }

    @Test
    void existsByProfissionalIdAndInicioAndStatusNotRetornaFalseQuandoSoExisteCanceladaTest() {
        Medico medico = persistirMedico("medico.existsprofcancelada@teste.com");
        Paciente paciente = persistirPaciente("paciente.existsprofcancelada@teste.com");
        LocalDateTime inicio = LocalDateTime.now().plusDays(10).withHour(9).withMinute(0).withSecond(0).withNano(0);

        entityManager.persistAndFlush(novaConsulta(paciente, medico, inicio, StatusConsulta.CANCELADA));

        assertFalse(consultaRepository.existsByProfissionalIdAndInicioAndStatusNot(
                medico.getId(), inicio, StatusConsulta.CANCELADA));
    }

    @Test
    void existsByPacienteIdAndInicioAndStatusNotRetornaTrueQuandoNaoCanceladaTest() {
        Medico medico = persistirMedico("medico.existspac@teste.com");
        Paciente paciente = persistirPaciente("paciente.existspac@teste.com");
        LocalDateTime inicio = LocalDateTime.now().plusDays(10).withHour(9).withMinute(0).withSecond(0).withNano(0);

        entityManager.persistAndFlush(novaConsulta(paciente, medico, inicio, StatusConsulta.AGENDADA));

        assertTrue(consultaRepository.existsByPacienteIdAndInicioAndStatusNot(
                paciente.getId(), inicio, StatusConsulta.CANCELADA));
    }

    @Test
    void findByPacienteIdOrderByInicioDescRetornaOrdenadoEFiltradoPorPacienteTest() {
        Medico medico = persistirMedico("medico.histpaciente@teste.com");
        Paciente paciente1 = persistirPaciente("paciente1.hist@teste.com");
        Paciente paciente2 = persistirPaciente("paciente2.hist@teste.com");

        LocalDateTime base = LocalDateTime.now().plusDays(10).withHour(9).withMinute(0).withSecond(0).withNano(0);

        Consulta maisAntiga = entityManager.persistAndFlush(
                novaConsulta(paciente1, medico, base, StatusConsulta.AGENDADA));
        Consulta maisRecente = entityManager.persistAndFlush(
                novaConsulta(paciente1, medico, base.plusDays(1), StatusConsulta.AGENDADA));
        entityManager.persistAndFlush(
                novaConsulta(paciente2, medico, base.plusDays(2), StatusConsulta.AGENDADA));

        List<Consulta> resultado = consultaRepository.findByPacienteIdOrderByInicioDesc(paciente1.getId());

        assertEquals(2, resultado.size());
        assertEquals(maisRecente.getId(), resultado.get(0).getId());
        assertEquals(maisAntiga.getId(), resultado.get(1).getId());
    }

    @Test
    void findByProfissionalIdOrderByInicioDescRetornaOrdenadoEFiltradoPorProfissionalTest() {
        Medico medico1 = persistirMedico("medico1.histprof@teste.com");
        Medico medico2 = persistirMedico("medico2.histprof@teste.com");
        Paciente paciente = persistirPaciente("paciente.histprof@teste.com");

        LocalDateTime base = LocalDateTime.now().plusDays(10).withHour(9).withMinute(0).withSecond(0).withNano(0);

        Consulta maisAntiga = entityManager.persistAndFlush(
                novaConsulta(paciente, medico1, base, StatusConsulta.AGENDADA));
        Consulta maisRecente = entityManager.persistAndFlush(
                novaConsulta(paciente, medico1, base.plusDays(1), StatusConsulta.AGENDADA));
        entityManager.persistAndFlush(
                novaConsulta(paciente, medico2, base.plusDays(2), StatusConsulta.AGENDADA));

        List<Consulta> resultado = consultaRepository.findByProfissionalIdOrderByInicioDesc(medico1.getId());

        assertEquals(2, resultado.size());
        assertEquals(maisRecente.getId(), resultado.get(0).getId());
        assertEquals(maisAntiga.getId(), resultado.get(1).getId());
    }

    @Test
    void findAllByOrderByInicioDescRetornaTodasOrdenadasTest() {
        Medico medico = persistirMedico("medico.todas@teste.com");
        Paciente paciente = persistirPaciente("paciente.todas@teste.com");

        LocalDateTime base = LocalDateTime.now().plusDays(10).withHour(9).withMinute(0).withSecond(0).withNano(0);

        Consulta meio = entityManager.persistAndFlush(
                novaConsulta(paciente, medico, base.plusDays(1), StatusConsulta.AGENDADA));
        Consulta maisAntiga = entityManager.persistAndFlush(
                novaConsulta(paciente, medico, base, StatusConsulta.AGENDADA));
        Consulta maisRecente = entityManager.persistAndFlush(
                novaConsulta(paciente, medico, base.plusDays(2), StatusConsulta.AGENDADA));

        List<Consulta> resultado = consultaRepository.findAllByOrderByInicioDesc();

        assertEquals(3, resultado.size());
        assertEquals(maisRecente.getId(), resultado.get(0).getId());
        assertEquals(meio.getId(), resultado.get(1).getId());
        assertEquals(maisAntiga.getId(), resultado.get(2).getId());
    }
}
