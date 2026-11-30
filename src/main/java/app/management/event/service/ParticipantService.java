package app.management.event.service;

import app.management.event.model.Participant;

import java.util.List;
import java.util.Optional;

public interface ParticipantService {

    Participant registerParticipant(Participant participant);

    Optional<Participant> findById(long id);

    List<Participant> findAll();

    boolean updateParticipant(Participant participant);

    boolean deleteParticipant(long id);
}