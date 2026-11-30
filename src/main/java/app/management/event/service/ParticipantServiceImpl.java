package app.management.event.service;

import app.management.event.model.*;
import app.management.event.repository.ParticipantRepository;
import app.management.event.util.InputValidator;

import java.util.List;
import java.util.Optional;

public class ParticipantServiceImpl implements ParticipantService {

    private final ParticipantRepository participantRepository;

    public ParticipantServiceImpl(ParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

    @Override
    public Participant registerParticipant(Participant participant) {

        validateParticipant(participant);

        if (participantRepository.findByEmail(participant.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        return participantRepository.create(participant);
    }

    @Override
    public Optional<Participant> findById(long id) {
        return participantRepository.findById(id);
    }

    @Override
    public List<Participant> findAll() {
        return participantRepository.findAll();
    }

    @Override
    public boolean updateParticipant(Participant participant) {

        validateParticipant(participant);

        Optional<Participant> existing = participantRepository.findByEmail(participant.getEmail());

        if (existing.isPresent() && existing.get().getId() != participant.getId()) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        return participantRepository.update(participant);
    }

    @Override
    public boolean deleteParticipant(long id) {
        return participantRepository.delete(id);
    }

    private void validateParticipant(Participant participant) {

        InputValidator.requireText(participant.getName(), "Participant name");

        InputValidator.validateEmail(participant.getEmail());

        InputValidator.validatePhone(participant.getPhone());

        if (participant instanceof Organization organization) {
            InputValidator
                    .requireText(organization.getRepresentativeName(), "Representative name"
            );
        }
    }
}