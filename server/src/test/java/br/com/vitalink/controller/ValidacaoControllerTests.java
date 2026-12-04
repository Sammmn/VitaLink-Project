package br.com.vitalink.controller;

import br.com.vitalink.model.Cargo;
import br.com.vitalink.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ValidacaoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private String tokenAdmin() {
        return jwtService.gerarToken(9001L, "admin@validacao.test", Cargo.ADMIN);
    }

    private String tokenPaciente(Long id) {
        return jwtService.gerarToken(id, "paciente@validacao.test", Cargo.PACIENTE);
    }

    
    // LoginDTO -- POST /auth/login 
    @Test
    void loginComEmailEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\",\"senha\":\"qualquer123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    void loginComSenhaEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"valido@teste.com\",\"senha\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    
    // UsuarioDTO -- POST /pacientes 
    @Test
    void cadastrarPacienteComNomeEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"email\":\"valido3@teste.com\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    @Test
    void cadastrarPacienteComEmailEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Nome Valido\",\"email\":\"\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    void cadastrarPacienteComEmailFormatoInvalidoRetorna400Test() throws Exception {
        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Nome Valido\",\"email\":\"nao-e-email\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    void cadastrarPacienteComSenhaEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Nome Valido\",\"email\":\"valido6@teste.com\",\"senha\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    @Test
    void cadastrarPacienteComSenhaCurtaRetorna400Test() throws Exception {
        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Nome Valido\",\"email\":\"valido7@teste.com\",\"senha\":\"Curta12\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    @Test
    void cadastrarPacienteComSenhaLongaDemaisRetorna400Test() throws Exception {
        String senhaCom73Caracteres = "A".repeat(73);

        mockMvc.perform(post("/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Nome Valido\",\"email\":\"valido8@teste.com\",\"senha\":\"" + senhaCom73Caracteres + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    
    // EspecialidadeDTO -- POST /api/especialidades 
    @Test
    void cadastrarEspecialidadeComNomeEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/api/especialidades")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    @Test
    void cadastrarEspecialidadeComNomeSoComEspacosRetorna400Test() throws Exception {
        mockMvc.perform(post("/api/especialidades")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    
    // ConsultaRequestDTO -- POST /consultas 
    @Test
    void agendarConsultaComProfissionalIdNuloRetorna400Test() throws Exception {
        mockMvc.perform(post("/consultas")
                        .header("Authorization", "Bearer " + tokenPaciente(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"09:00:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.profissionalId").exists());
    }

    @Test
    void agendarConsultaComDataNulaRetorna400Test() throws Exception {
        mockMvc.perform(post("/consultas")
                        .header("Authorization", "Bearer " + tokenPaciente(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"profissionalId\":1,\"horario\":\"09:00:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.data").exists());
    }

    @Test
    void agendarConsultaComHorarioNuloRetorna400Test() throws Exception {
        mockMvc.perform(post("/consultas")
                        .header("Authorization", "Bearer " + tokenPaciente(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"profissionalId\":1,\"data\":\"2027-01-10\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.horario").exists());
    }


    // AgendaRequestDTO -- POST /api/agendas
    @Test
    void criarAgendaComDataNulaRetorna400Test() throws Exception {
        mockMvc.perform(post("/api/agendas")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"profissionalId\":1,\"horario\":\"09:00:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.data").exists());
    }

    @Test
    void criarAgendaComHorarioNuloRetorna400Test() throws Exception {
        mockMvc.perform(post("/api/agendas")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"profissionalId\":1,\"data\":\"2027-01-10\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.horario").exists());
    }


    // AgendaUpdateRequestDTO -- PUT /api/agendas/{id}
    @Test
    void atualizarAgendaComDataNulaRetorna400Test() throws Exception {
        mockMvc.perform(put("/api/agendas/1")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"horario\":\"09:00:00\",\"disponivel\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.data").exists());
    }

    @Test
    void atualizarAgendaComHorarioNuloRetorna400Test() throws Exception {
        mockMvc.perform(put("/api/agendas/1")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"disponivel\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.horario").exists());
    }

    @Test
    void atualizarAgendaComDisponivelNuloRetorna400Test() throws Exception {
        mockMvc.perform(put("/api/agendas/1")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":\"2027-01-10\",\"horario\":\"09:00:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.disponivel").exists());
    }


    // PsicologoDTO -- POST /psicologos
    @Test
    void cadastrarPsicologoComRegistroProfissionalEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/psicologos")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Psicologo Valido","email":"psico14@teste.com",
                                "senha":"SenhaForte123","registroProfissional":"",
                                "valorConsulta":100.00}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.registroProfissional").exists());
    }

    @Test
    void cadastrarPsicologoComValorConsultaNuloRetorna400Test() throws Exception {
        mockMvc.perform(post("/psicologos")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Psicologo Valido","email":"psico15@teste.com",
                                "senha":"SenhaForte123","registroProfissional":"CRP-22222"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.valorConsulta").exists());
    }

    @Test
    void cadastrarPsicologoComValorConsultaZeradoRetorna400Test() throws Exception {
        mockMvc.perform(post("/psicologos")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Psicologo Valido","email":"psico16@teste.com",
                                "senha":"SenhaForte123","registroProfissional":"CRP-33333",
                                "valorConsulta":0.00}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.valorConsulta").exists());
    }

    
    // Corpo malformado/ausente 
    @Test
    void cadastrarMedicoComJsonMalformadoRetorna400Test() throws Exception {
        mockMvc.perform(post("/medicos")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição ausente ou malformado."));
    }

    
    // POST /medicos e /administradores
    @Test
    void cadastrarMedicoComNomeEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/medicos")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"email\":\"medico18@teste.com\",\"senha\":\"SenhaForte123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists());
    }

    @Test
    void cadastrarAdministradorComNomeEmBrancoRetorna400Test() throws Exception {
        mockMvc.perform(post("/administradores")
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"email\":\"admin19@teste.com\",\"senha\":\"SenhaForte123\",\"nivelAcesso\":\"GERAL\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists());
    }
}
