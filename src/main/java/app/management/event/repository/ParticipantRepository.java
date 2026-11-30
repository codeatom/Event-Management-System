package app.management.event.repository;

import app.management.event.model.Participant;

import java.util.List;
import java.util.Optional;

public interface ParticipantRepository {

    Participant create(Participant participant);

    Optional<Participant> findById(long id);

    List<Participant> findAll();

    boolean update(Participant participant);

    boolean delete(long id);

    Optional<Participant> findByEmail(String email);
}