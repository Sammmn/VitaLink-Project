package br.com.vitalink.service;

import br.com.vitalink.dto.request.AgendaRequestDTO;
import br.com.vitalink.dto.request.AgendaUpdateRequestDTO;
import br.com.vitalink.dto.response.AgendaResponseDTO;
import br.com.vitalink.dto.response.HorarioDisponivelDTO;
import br.com.vitalink.dto.response.HorariosDisponiveisPorDataDTO;
import br.com.vitalink.exception.ConflitoException;
import br.com.vitalink.exception.RecursoNaoEncontradoException;
import br.com.vitalink.exception.RegraNegocioException;
import br.com.vitalink.model.Agenda;
import br.com.vitalink.model.Cargo;
import br.com.vitalink.model.Profissional;
import br.com.vitalink.repositories.AgendaRepository;
import br.com.vitalink.repositories.ProfissionalRepository;
import br.com.vitalink.security.UsuarioAutenticado;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgendaService {

    private final AgendaRepository agendaRepository;
    private final ProfissionalRepository profissionalRepository;

    public AgendaService(AgendaRepository agendaRepository, ProfissionalRepository profissionalRepository) {
        this.agendaRepository = agendaRepository;
        this.profissionalRepository = profissionalRepository;
    }

    public HorariosDisponiveisPorDataDTO buscarHorariosDisponiveis(Long medicoId, LocalDate data) {
        List<Agenda> agendas = agendaRepository.findByProfissionalIdAndData(medicoId, data);

        return new HorariosDisponiveisPorDataDTO(
                data,
                agendas.stream()
                        .map(HorarioDisponivelDTO::new)
                        .collect(Collectors.toList())
        );
    }

    @Transactional
    public AgendaResponseDTO criarAgenda(AgendaRequestDTO dto, UsuarioAutenticado usuario) {
        Long profissionalId = resolverProfissionalId(dto.getProfissionalId(), usuario);

        if (dto.getData().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("Não é possível cadastrar disponibilidade para uma data no passado.");
        }

        Profissional profissional = profissionalRepository.findById(profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional não encontrado com o ID: " + profissionalId));

        if (agendaRepository.findByProfissionalIdAndDataAndHorario(profissionalId, dto.getData(), dto.getHorario()).isPresent()) {
            throw new ConflitoException("Já existe um horário cadastrado para este profissional nesta data e horário.");
        }

        Agenda agenda = new Agenda();
        agenda.setProfissional(profissional);
        agenda.setData(dto.getData());
        agenda.setHorario(dto.getHorario());
        agenda.setDisponivel(true);

        return new AgendaResponseDTO(agendaRepository.save(agenda));
    }

    @Transactional
    public AgendaResponseDTO atualizarAgenda(Long id, AgendaUpdateRequestDTO dto, UsuarioAutenticado usuario) {
        Agenda agenda = agendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Horário não encontrado com o ID: " + id));

        if (usuario.cargo() == Cargo.PROFISSIONAL && !agenda.getProfissional().getId().equals(usuario.id())) {
            throw new AccessDeniedException("Acesso negado");
        }

        if (dto.getData().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("Não é possível definir disponibilidade para uma data no passado.");
        }

        boolean mudouHorario = !agenda.getData().equals(dto.getData()) || !agenda.getHorario().equals(dto.getHorario());
        if (mudouHorario && agendaRepository
                .findByProfissionalIdAndDataAndHorario(agenda.getProfissional().getId(), dto.getData(), dto.getHorario())
                .isPresent()) {
            throw new ConflitoException("Já existe um horário cadastrado para este profissional nesta data e horário.");
        }

        agenda.setData(dto.getData());
        agenda.setHorario(dto.getHorario());
        agenda.setDisponivel(dto.getDisponivel());

        return new AgendaResponseDTO(agendaRepository.save(agenda));
    }

    private Long resolverProfissionalId(Long profissionalIdInformado, UsuarioAutenticado usuario) {
        if (usuario.cargo() == Cargo.PROFISSIONAL) {
            return usuario.id();
        }
        if (profissionalIdInformado == null) {
            throw new RegraNegocioException("O ID do profissional é obrigatório.");
        }
        return profissionalIdInformado;
    }
}
