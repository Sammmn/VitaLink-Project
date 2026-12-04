package br.com.vitalink.service;

import br.com.vitalink.dto.request.PacienteDTO;
import br.com.vitalink.dto.request.UsuarioDTO;
import br.com.vitalink.dto.response.PacienteResponseDTO;
import br.com.vitalink.exception.ConflitoException;
import br.com.vitalink.exception.RecursoNaoEncontradoException;
import br.com.vitalink.model.Cargo;
import br.com.vitalink.model.Paciente;
import br.com.vitalink.repositories.ConsultaRepository;
import br.com.vitalink.repositories.PacienteRepository;
import br.com.vitalink.repositories.UsuarioRepository;
import br.com.vitalink.util.Textos;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConsultaRepository consultaRepository;
    private final PasswordEncoder passwordEncoder;

    public PacienteService(PacienteRepository pacienteRepository,
                           UsuarioRepository usuarioRepository,
                           ConsultaRepository consultaRepository,
                           PasswordEncoder passwordEncoder) {
        this.pacienteRepository = pacienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.consultaRepository = consultaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Paciente cadastrar(UsuarioDTO dto) {
        String email = Textos.normalizarEmail(dto.getEmail());
        String cpf = Textos.textoOuNull(dto.getCpf());

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("Email já cadastrado.");
        }
        if (cpf != null && usuarioRepository.existsByCpf(cpf)) {
            throw new ConflitoException("CPF já cadastrado.");
        }

        Paciente paciente = new Paciente();
        paciente.setNome(dto.getNome().trim());
        paciente.setCpf(cpf);
        paciente.setEmail(email);
        paciente.setTelefone(Textos.textoOuNull(dto.getTelefone()));
        paciente.setSenha(passwordEncoder.encode(dto.getSenha()));
        paciente.setCargo(Cargo.PACIENTE);

        return pacienteRepository.save(paciente);
    }

    @Transactional(readOnly = true)
    public List<PacienteResponseDTO> listarTodos() {
        return pacienteRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(PacienteResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public PacienteResponseDTO buscarPorId(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado com o ID: " + id));
        return new PacienteResponseDTO(paciente);
    }

    @Transactional
    public PacienteResponseDTO atualizar(Long id, PacienteDTO dto) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado com o ID: " + id));

        String email = Textos.normalizarEmail(dto.getEmail());
        String cpf = Textos.textoOuNull(dto.getCpf());

        if (!paciente.getEmail().equalsIgnoreCase(email) && usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflitoException("Email já cadastrado.");
        }
        if (cpf != null && !cpf.equals(paciente.getCpf()) && usuarioRepository.existsByCpf(cpf)) {
            throw new ConflitoException("CPF já cadastrado.");
        }

        paciente.setNome(dto.getNome().trim());
        paciente.setCpf(cpf);
        paciente.setEmail(email);
        paciente.setTelefone(Textos.textoOuNull(dto.getTelefone()));

        if (dto.getSenha() != null && !dto.getSenha().isBlank()) {
            paciente.setSenha(passwordEncoder.encode(dto.getSenha()));
        }

        return new PacienteResponseDTO(pacienteRepository.save(paciente));
    }

    @Transactional
    public void remover(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado com o ID: " + id));

        if (consultaRepository.existsByPacienteId(id)) {
            throw new ConflitoException("Não é possível remover um paciente que possui consultas registradas.");
        }

        pacienteRepository.delete(paciente);
    }
}