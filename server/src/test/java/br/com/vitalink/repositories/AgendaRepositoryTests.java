package br.com.vitalink.repositories;

import br.com.vitalink.model.Agenda;
import br.com.vitalink.model.Medico;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class AgendaRepositoryTests {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AgendaRepository agendaRepository;

    private Medico persistirMedico(String email) {
        Medico medico = new Medico();
        medico.setNome("Medico Agenda");
        medico.setEmail(email);
        medico.setSenha("hash-irrelevante");
        return entityManager.persistAndFlush(medico);
    }

    private Agenda novaAgenda(Medico medico, LocalDate data, LocalTime horario) {
        Agenda agenda = new Agenda();
        agenda.setProfissional(medico);
        agenda.setData(data);
        agenda.setHorario(horario);
        agenda.setDisponivel(true);
        return agenda;
    }

    @Test
    void findByProfissionalIdAndDataRetornaApenasDaqueleProfissionalEDataTest() {
        Medico medico1 = persistirMedico("medico1.agenda@teste.com");
        Medico medico2 = persistirMedico("medico2.agenda@teste.com");

        LocalDate data = LocalDate.now().plusDays(5);
        LocalDate outraData = LocalDate.now().plusDays(6);

        entityManager.persistAndFlush(novaAgenda(medico1, data, LocalTime.of(9, 0)));
        entityManager.persistAndFlush(novaAgenda(medico1, data, LocalTime.of(10, 0)));
        entityManager.persistAndFlush(novaAgenda(medico2, data, LocalTime.of(9, 0)));
        entityManager.persistAndFlush(novaAgenda(medico1, outraData, LocalTime.of(9, 0)));

        List<Agenda> resultado = agendaRepository.findByProfissionalIdAndData(medico1.getId(), data);

        assertEquals(2, resultado.size());
        assertTrue(resultado.stream().allMatch(a -> a.getProfissional().getId().equals(medico1.getId())));
        assertTrue(resultado.stream().allMatch(a -> a.getData().equals(data)));
    }

    @Test
    void findByProfissionalIdAndDataAndHorarioRetornaOptionalPresenteTest() {
        Medico medico = persistirMedico("medico.horario@teste.com");
        LocalDate data = LocalDate.now().plusDays(5);
        LocalTime horario = LocalTime.of(9, 0);

        Agenda salva = entityManager.persistAndFlush(novaAgenda(medico, data, horario));

        Optional<Agenda> encontrada = agendaRepository.findByProfissionalIdAndDataAndHorario(medico.getId(), data, horario);

        assertTrue(encontrada.isPresent());
        assertEquals(salva.getId(), encontrada.get().getId());
    }

    @Test
    void findByProfissionalIdAndDataAndHorarioRetornaOptionalVazioQuandoHorarioDiferenteTest() {
        Medico medico = persistirMedico("medico.semhorario@teste.com");
        LocalDate data = LocalDate.now().plusDays(5);

        entityManager.persistAndFlush(novaAgenda(medico, data, LocalTime.of(9, 0)));

        Optional<Agenda> resultado = agendaRepository.findByProfissionalIdAndDataAndHorario(medico.getId(), data, LocalTime.of(10, 0));

        assertTrue(resultado.isEmpty());
    }
}
