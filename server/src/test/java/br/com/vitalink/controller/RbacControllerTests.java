package br.com.vitalink.controller;

import br.com.vitalink.model.Agenda;
import br.com.vitalink.model.Cargo;
import br.com.vitalink.model.Medico;
import br.com.vitalink.model.Paciente;
import br.com.vitalink.repositories.AgendaRepository;
import br.com.vitalink.repositories.MedicoRepository;
import br.com.vitalink.repositories.PacienteRepository;
import br.com.vitalink.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RbacControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private AgendaRepository agendaRepository;

    private String tokenAdmin() {
        return jwtService.gerarToken(9001L, "admin@rbac.test", Cargo.ADMIN);
    }

    private String tokenProfissional(Long id) {
        return jwtService.gerarToken(id, "profissional@rbac.test", Cargo.PROFISSIONAL);
    }

    private String tokenPaciente(Long id) {
        return jwtService.gerarToken(id, "paciente@rbac.test", Cargo.PACIENTE);
    }

    private Medico salvarMedico() {
        Medico medico = new Medico();
        medico.setNome("Dr. Fixture RBAC");
        medico.setEmail("medico.fixture.rbac@teste.com");
        medico.setSenha("hash-irrelevante");
        return medicoRepository.save(medico);
    }

    private Paciente salvarPaciente() {
        Paciente paciente = new Paciente();
        paciente.setNome("Paciente Fixture RBAC");
        paciente.setEmail("paciente.fixture.rbac@teste.com");
        paciente.setSenha("hash-irrelevante");
        return pacienteRepository.save(paciente);
    }

    private Agenda salvarAgenda(Medico medico) {
        Agenda agenda = new Agenda();
        agenda.setProfissional(medico);
        agenda.setData(LocalDate.now().plusDays(5));
        agenda.setHorario(LocalTime.of(9, 0));
        agenda.setDisponivel(true);
        return agendaRepository.save(agenda);
    }

    
    // POST /api/especialidades     
    @Test
    void cadastrarEspecialidadeComTokenAdminRetorna201Test() throws Exception {
        mockMvc.perform(post("/api/especialidades")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cardiologia RBAC\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void cadastrarEspecialidadeComTokenProfissionalRetorna403Test() throws Exception {
        mockMvc.perform(post("/api/especialidades")
                        .header("Authorization", "Bearer " + tokenProfissional(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cardiologia RBAC\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void cadastrarEspecialidadeComTokenPacienteRetorna403Test() throws Exception {
        mockMvc.perform(post("/api/especialidades")
                        .header("Authorization", "Bearer " + tokenPaciente(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cardiologia RBAC\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void cadastrarEspecialidadeSemTokenRetorna401Test() throws Exception {
        mockMvc.perform(post("/api/especialidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cardiologia RBAC\"}"))
                .andExpect(status().isUnauthorized());
    }

    
    // POST /medicos
    @Test
    void cadastrarMedicoComTokenAdminRetorna201Test() throws Exception {
        mockMvc.perform(post("/medicos")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Dra. Admin Cria\",\"email\":\"medico.rbac@teste.com\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void cadastrarMedicoComTokenProfissionalRetorna403Test() throws Exception {
        mockMvc.perform(post("/medicos")
                        .header("Authorization", "Bearer " + tokenProfissional(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Dra. Admin Cria\",\"email\":\"medico.rbac@teste.com\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void cadastrarMedicoSemTokenRetorna401Test() throws Exception {
        mockMvc.perform(post("/medicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Dra. Admin Cria\",\"email\":\"medico.rbac@teste.com\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isUnauthorized());
    }

    
    // POST /administradores — somente ADMIN
    @Test
    void cadastrarAdministradorComTokenAdminRetorna201Test() throws Exception {
        mockMvc.perform(post("/administradores")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Admin Via Admin\",\"email\":\"admin.rbac@teste.com\",\"senha\":\"SenhaForte123\",\"nivelAcesso\":\"GERAL\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void cadastrarAdministradorComTokenPacienteRetorna403Test() throws Exception {
        mockMvc.perform(post("/administradores")
                        .header("Authorization", "Bearer " + tokenPaciente(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Admin Via Admin\",\"email\":\"admin.rbac@teste.com\",\"senha\":\"SenhaForte123\",\"nivelAcesso\":\"GERAL\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void cadastrarAdministradorSemTokenRetorna401Test() throws Exception {
        mockMvc.perform(post("/administradores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Admin Via Admin\",\"email\":\"admin.rbac@teste.com\",\"senha\":\"SenhaForte123\",\"nivelAcesso\":\"GERAL\"}"))
                .andExpect(status().isUnauthorized());
    }

    
    // POST /psicologos — somente ADMIN
    @Test
    void cadastrarPsicologoComTokenAdminRetorna201Test() throws Exception {
        mockMvc.perform(post("/psicologos")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Psicologo RBAC","email":"psicologo.rbac@teste.com",
                                "senha":"SenhaForte123","registroProfissional":"CRP-11111",
                                "valorConsulta":150.00}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void cadastrarPsicologoComTokenProfissionalRetorna403Test() throws Exception {
        mockMvc.perform(post("/psicologos")
                        .header("Authorization", "Bearer " + tokenProfissional(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Psicologo RBAC","email":"psicologo.rbac@teste.com",
                                "senha":"SenhaForte123","registroProfissional":"CRP-11111",
                                "valorConsulta":150.00}
                                """))
                .andExpect(status().isForbidden());
    }

    
    // POST /fisioterapeutas 
    @Test
    void cadastrarFisioterapeutaComTokenAdminRetorna404PorFuncionalidadeNaoImplementadaTest() throws Exception {
        mockMvc.perform(post("/fisioterapeutas")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cadastrarFisioterapeutaComTokenPacienteRetorna403Test() throws Exception {
        mockMvc.perform(post("/fisioterapeutas")
                        .header("Authorization", "Bearer " + tokenPaciente(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }


    // POST /api/agendas
    @Test
    void criarAgendaComTokenAdminRetorna201Test() throws Exception {
        Medico medico = salvarMedico();

        mockMvc.perform(post("/api/agendas")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"profissionalId\":" + medico.getId() + ",\"data\":\"2027-01-10\",\"horario\":\"09:00:00\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void criarAgendaComTokenProfissionalRetorna201Test() throws Exception {
        Medico medico = salvarMedico();

        mockMvc.perform(post("/api/agendas")
                        .header("Authorization", "Bearer " + tokenProfissional(medico.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"09:00:00\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void criarAgendaComTokenPacienteRetorna403Test() throws Exception {
        mockMvc.perform(post("/api/agendas")
                        .header("Authorization", "Bearer " + tokenPaciente(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"09:00:00\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void criarAgendaSemTokenRetorna401Test() throws Exception {
        mockMvc.perform(post("/api/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"09:00:00\"}"))
                .andExpect(status().isUnauthorized());
    }


    // PUT /api/agendas/{id}
    @Test
    void atualizarAgendaComTokenAdminRetorna200Test() throws Exception {
        Agenda agenda = salvarAgenda(salvarMedico());

        mockMvc.perform(put("/api/agendas/" + agenda.getId())
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"10:00:00\",\"disponivel\":false}"))
                .andExpect(status().isOk());
    }

    @Test
    void atualizarAgendaComTokenProfissionalDonoRetorna200Test() throws Exception {
        Medico medico = salvarMedico();
        Agenda agenda = salvarAgenda(medico);

        mockMvc.perform(put("/api/agendas/" + agenda.getId())
                        .header("Authorization", "Bearer " + tokenProfissional(medico.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"10:00:00\",\"disponivel\":false}"))
                .andExpect(status().isOk());
    }

    @Test
    void atualizarAgendaComTokenProfissionalNaoDonoRetorna403Test() throws Exception {
        Medico medico = salvarMedico();
        Agenda agenda = salvarAgenda(medico);

        mockMvc.perform(put("/api/agendas/" + agenda.getId())
                        .header("Authorization", "Bearer " + tokenProfissional(medico.getId() + 999))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"10:00:00\",\"disponivel\":false}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void atualizarAgendaComTokenPacienteRetorna403Test() throws Exception {
        Agenda agenda = salvarAgenda(salvarMedico());

        mockMvc.perform(put("/api/agendas/" + agenda.getId())
                        .header("Authorization", "Bearer " + tokenPaciente(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"10:00:00\",\"disponivel\":false}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void atualizarAgendaSemTokenRetorna401Test() throws Exception {
        Agenda agenda = salvarAgenda(salvarMedico());

        mockMvc.perform(put("/api/agendas/" + agenda.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"10:00:00\",\"disponivel\":false}"))
                .andExpect(status().isUnauthorized());
    }

    
    // POST /pacientes 
    @Test
    void cadastrarPacienteSemTokenRetorna201Test() throws Exception {
        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Paciente Publico\",\"email\":\"paciente.publico.rbac@teste.com\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isCreated());
    }

    
    // POST /consultas 
    @Test
    void agendarConsultaComTokenPacienteRetorna201Test() throws Exception {
        Medico medico = salvarMedico();
        Paciente paciente = salvarPaciente();

        LocalDate data = LocalDate.now().plusDays(10);
        LocalTime horario = LocalTime.of(9, 0);

        Agenda agenda = new Agenda();
        agenda.setProfissional(medico);
        agenda.setData(data);
        agenda.setHorario(horario);
        agenda.setDisponivel(true);
        agendaRepository.save(agenda);

        String corpo = String.format(
                "{\"profissionalId\":%d,\"data\":\"%s\",\"horario\":\"09:00:00\"}",
                medico.getId(), data);

        mockMvc.perform(post("/consultas")
                        .header("Authorization", "Bearer " + tokenPaciente(paciente.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());
    }

    @Test
    void agendarConsultaComTokenProfissionalRetorna403Test() throws Exception {
        mockMvc.perform(post("/consultas")
                        .header("Authorization", "Bearer " + tokenProfissional(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void agendarConsultaComTokenAdminRetorna403Test() throws Exception {
        mockMvc.perform(post("/consultas")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void agendarConsultaSemTokenRetorna401Test() throws Exception {
        mockMvc.perform(post("/consultas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    
    // GET /consultas/historico 
    @Test
    void consultarHistoricoComTokenPacienteRetorna200Test() throws Exception {
        Paciente paciente = salvarPaciente();

        mockMvc.perform(get("/consultas/historico")
                        .header("Authorization", "Bearer " + tokenPaciente(paciente.getId())))
                .andExpect(status().isOk());
    }

    @Test
    void consultarHistoricoComTokenProfissionalRetorna200Test() throws Exception {
        Medico medico = salvarMedico();

        mockMvc.perform(get("/consultas/historico")
                        .header("Authorization", "Bearer " + tokenProfissional(medico.getId())))
                .andExpect(status().isOk());
    }

    @Test
    void consultarHistoricoComTokenAdminRetorna200Test() throws Exception {
        mockMvc.perform(get("/consultas/historico")
                        .header("Authorization", "Bearer " + tokenAdmin()))
                .andExpect(status().isOk());
    }

    @Test
    void consultarHistoricoSemTokenRetorna401Test() throws Exception {
        mockMvc.perform(get("/consultas/historico"))
                .andExpect(status().isUnauthorized());
    }

    
    // anyRequest().authenticated() 
    @Test
    void buscarUsuarioAutenticadoComTokenValidoRetorna200Test() throws Exception {
        Paciente paciente = salvarPaciente();

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + tokenPaciente(paciente.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("paciente.fixture.rbac@teste.com"));
    }

    @Test
    void buscarUsuarioAutenticadoSemTokenRetorna401Test() throws Exception {
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void buscarUsuarioAutenticadoComTokenAdulteradoRetorna401Test() throws Exception {
        String token = tokenAdmin();
        String tokenAdulterado = token.substring(0, token.length() - 1)
                + (token.charAt(token.length() - 1) == 'A' ? 'B' : 'A');

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + tokenAdulterado))
                .andExpect(status().isUnauthorized());
    }

    
    // POST /auth/login e /auth/register 
    @Test
    void registrarPacienteViaAuthRegisterSemTokenRetorna201Test() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Via Auth Register\",\"email\":\"via.auth.register.rbac@teste.com\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isCreated());
    }
    
    @Test
    void loginSemTokenNaoEhBarradoPorFaltaDeAutenticacaoTest() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nao-existe@teste.com\",\"senha\":\"qualquer123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos."));
    }
}
