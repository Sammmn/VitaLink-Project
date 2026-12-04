package br.com.vitalink.config;

import br.com.vitalink.dto.request.AdministradorDTO;
import br.com.vitalink.dto.request.EspecialidadeDTO;
import br.com.vitalink.dto.request.MedicoDTO;
import br.com.vitalink.dto.request.UsuarioDTO;
import br.com.vitalink.model.Agenda;
import br.com.vitalink.model.Especialidade;
import br.com.vitalink.model.Medico;
import br.com.vitalink.repositories.AgendaRepository;
import br.com.vitalink.repositories.EspecialidadeRepository;
import br.com.vitalink.repositories.UsuarioRepository;
import br.com.vitalink.service.AdministradorService;
import br.com.vitalink.service.EspecialidadeService;
import br.com.vitalink.service.MedicoService;
import br.com.vitalink.service.PacienteService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final EspecialidadeRepository especialidadeRepository;
    private final AgendaRepository agendaRepository;
    private final EspecialidadeService especialidadeService;
    private final AdministradorService administradorService;
    private final MedicoService medicoService;
    private final PacienteService pacienteService;

    public DataSeeder(
            UsuarioRepository usuarioRepository,
            EspecialidadeRepository especialidadeRepository,
            AgendaRepository agendaRepository,
            EspecialidadeService especialidadeService,
            AdministradorService administradorService,
            MedicoService medicoService,
            PacienteService pacienteService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.especialidadeRepository = especialidadeRepository;
        this.agendaRepository = agendaRepository;
        this.especialidadeService = especialidadeService;
        this.administradorService = administradorService;
        this.medicoService = medicoService;
        this.pacienteService = pacienteService;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        for (String nome : List.of("Cardiologia", "Dermatologia", "Ortopedia")) {
            EspecialidadeDTO espDto = new EspecialidadeDTO();
            espDto.setNome(nome);
            especialidadeService.cadastrar(espDto);
        }
        Especialidade cardiologia = especialidadeRepository.findAll().get(0);

        AdministradorDTO admin = new AdministradorDTO();
        admin.setNome("Administrador VitaLink");
        admin.setEmail("admin@vitalink.com");
        admin.setSenha("Admin@1234");
        admin.setTelefone("71999990001");
        admin.setNivelAcesso("TOTAL");
        administradorService.cadastrar(admin);

        MedicoDTO medicoDto = new MedicoDTO();
        medicoDto.setNome("Dr. Carlos Mendes");
        medicoDto.setEmail("medico@vitalink.com");
        medicoDto.setSenha("Medico@1234");
        medicoDto.setTelefone("71999990002");
        medicoDto.setRegistroProfissional("CRM-BA 12345");
        medicoDto.setBiografia("Especialista em cardiologia clínica e preventiva.");
        medicoDto.setValorConsulta(new BigDecimal("200.00"));
        medicoDto.setEspecialidades(List.of(cardiologia.getId()));
        Medico medicoSalvo = medicoService.cadastrar(medicoDto);

        UsuarioDTO paciente = new UsuarioDTO();
        paciente.setNome("Ana Beatriz Santos");
        paciente.setEmail("paciente@vitalink.com");
        paciente.setSenha("Paciente@1234");
        paciente.setTelefone("71999990003");
        pacienteService.cadastrar(paciente);

        LocalDate amanha = LocalDate.now().plusDays(1);
        for (LocalTime hora : List.of(LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(14, 0))) {
            Agenda slot = new Agenda();
            slot.setProfissional(medicoSalvo);
            slot.setData(amanha);
            slot.setHorario(hora);
            slot.setDisponivel(true);
            agendaRepository.save(slot);
        }
    }
}package br.com.vitalink.config;

import br.com.vitalink.dto.request.AdministradorDTO;
import br.com.vitalink.dto.request.EspecialidadeDTO;
import br.com.vitalink.dto.request.MedicoDTO;
import br.com.vitalink.dto.request.UsuarioDTO;
import br.com.vitalink.model.Agenda;
import br.com.vitalink.model.Especialidade;
import br.com.vitalink.model.Medico;
import br.com.vitalink.repositories.AgendaRepository;
import br.com.vitalink.repositories.EspecialidadeRepository;
import br.com.vitalink.repositories.UsuarioRepository;
import br.com.vitalink.service.AdministradorService;
import br.com.vitalink.service.EspecialidadeService;
import br.com.vitalink.service.MedicoService;
import br.com.vitalink.service.PacienteService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final EspecialidadeRepository especialidadeRepository;
    private final AgendaRepository agendaRepository;
    private final EspecialidadeService especialidadeService;
    private final AdministradorService administradorService;
    private final MedicoService medicoService;
    private final PacienteService pacienteService;

    public DataSeeder(
            UsuarioRepository usuarioRepository,
            EspecialidadeRepository especialidadeRepository,
            AgendaRepository agendaRepository,
            EspecialidadeService especialidadeService,
            AdministradorService administradorService,
            MedicoService medicoService,
            PacienteService pacienteService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.especialidadeRepository = especialidadeRepository;
        this.agendaRepository = agendaRepository;
        this.especialidadeService = especialidadeService;
        this.administradorService = administradorService;
        this.medicoService = medicoService;
        this.pacienteService = pacienteService;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        for (String nome : List.of("Cardiologia", "Dermatologia", "Ortopedia")) {
            EspecialidadeDTO espDto = new EspecialidadeDTO();
            espDto.setNome(nome);
            especialidadeService.cadastrar(espDto);
        }
        Especialidade cardiologia = especialidadeRepository.findAll().get(0);

        AdministradorDTO admin = new AdministradorDTO();
        admin.setNome("Administrador VitaLink");
        admin.setEmail("admin@vitalink.com");
        admin.setSenha("Admin@1234");
        admin.setTelefone("71999990001");
        admin.setNivelAcesso("TOTAL");
        administradorService.cadastrar(admin);

        MedicoDTO medicoDto = new MedicoDTO();
        medicoDto.setNome("Dr. Carlos Mendes");
        medicoDto.setEmail("medico@vitalink.com");
        medicoDto.setSenha("Medico@1234");
        medicoDto.setTelefone("71999990002");
        medicoDto.setRegistroProfissional("CRM-BA 12345");
        medicoDto.setBiografia("Especialista em cardiologia clínica e preventiva.");
        medicoDto.setValorConsulta(new BigDecimal("200.00"));
        medicoDto.setEspecialidades(List.of(cardiologia.getId()));
        Medico medicoSalvo = medicoService.cadastrar(medicoDto);

        UsuarioDTO paciente = new UsuarioDTO();
        paciente.setNome("Ana Beatriz Santos");
        paciente.setEmail("paciente@vitalink.com");
        paciente.setSenha("Paciente@1234");
        paciente.setTelefone("71999990003");
        pacienteService.cadastrar(paciente);

        LocalDate amanha = LocalDate.now().plusDays(1);
        for (LocalTime hora : List.of(LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(14, 0))) {
            Agenda slot = new Agenda();
            slot.setProfissional(medicoSalvo);
            slot.setData(amanha);
            slot.setHorario(hora);
            slot.setDisponivel(true);
            agendaRepository.save(slot);
        }
    }
}