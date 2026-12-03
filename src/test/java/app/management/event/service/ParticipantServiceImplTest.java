package app.management.event.service;

import app.management.event.model.Individual;
import app.management.event.model.Organization;
import app.management.event.model.Participant;
import app.management.event.repository.ParticipantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParticipantServiceImplTest {

    @Mock
    private ParticipantRepository participantRepository;

    @InjectMocks
    private ParticipantServiceImpl participantService;

    private Individual individual;
    private Organization organization;

    @BeforeEach
    void setUp() {
        individual = new Individual(
                1, "John Doe", "john@example.com", "0701234567"
        );

        organization = new Organization(
                2, "ABC Company", "contact@abc.com",
                "0701234567", "Jane Smith"
        );
    }

    @Test
    void registerIndividualSuccessfully() {
        when(participantRepository.findByEmail(individual.getEmail()))
                .thenReturn(Optional.empty());

        when(participantRepository.create(individual))
                .thenReturn(individual);

        Participant result =
                participantService.registerParticipant(individual);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals("INDIVIDUAL", result.getParticipantType());

        verify(participantRepository).create(individual);
    }

    @Test
    void registerOrganizationSuccessfully() {
        when(participantRepository.findByEmail(organization.getEmail()))
                .thenReturn(Optional.empty());

        when(participantRepository.create(organization))
                .thenReturn(organization);

        Participant result =
                participantService.registerParticipant(organization);

        assertNotNull(result);
        assertEquals("ABC Company", result.getName());
        assertEquals("ORGANIZATION", result.getParticipantType());

        Organization resultOrganization = (Organization) result;

        assertEquals("Jane Smith",
                resultOrganization.getRepresentativeName());

        verify(participantRepository).create(organization);
    }

    @Test
    void registerParticipantRejectsDuplicateEmail() {
        when(participantRepository.findByEmail(individual.getEmail()))
                .thenReturn(Optional.of(individual));

        assertThrows(IllegalArgumentException.class,
                () -> participantService.registerParticipant(individual));

        verify(participantRepository, never()).create(any());
    }

    @Test
    void registerParticipantRejectsEmptyName() {
        Individual invalid = new Individual(
                0, " ", "john@example.com", "0701234567"
        );

        assertThrows(IllegalArgumentException.class,
                () -> participantService.registerParticipant(invalid));

        verifyNoInteractions(participantRepository);
    }

    @Test
    void registerParticipantRejectsInvalidEmail() {
        Individual invalid = new Individual(
                0, "John Doe", "invalid-email", "0701234567"
        );

        assertThrows(IllegalArgumentException.class,
                () -> participantService.registerParticipant(invalid));

        verifyNoInteractions(participantRepository);
    }

    @Test
    void registerParticipantRejectsInvalidPhone() {
        Individual invalid = new Individual(
                0, "John Doe", "john@example.com", "abc"
        );

        assertThrows(IllegalArgumentException.class,
                () -> participantService.registerParticipant(invalid));

        verifyNoInteractions(participantRepository);
    }

    @Test
    void registerOrganizationRejectsEmptyRepresentativeName() {
        Organization invalid = new Organization(
                0, "ABC Company", "contact@abc.com",
                "0701234567", " "
        );

        assertThrows(IllegalArgumentException.class,
                () -> participantService.registerParticipant(invalid));

        verifyNoInteractions(participantRepository);
    }

    @Test
    void findByIdReturnsParticipant() {
        when(participantRepository.findById(1))
                .thenReturn(Optional.of(individual));

        Optional<Participant> result =
                participantService.findById(1);

        assertTrue(result.isPresent());
        assertEquals(individual, result.get());
    }

    @Test
    void findByIdReturnsEmptyWhenParticipantDoesNotExist() {
        when(participantRepository.findById(99))
                .thenReturn(Optional.empty());

        assertTrue(participantService.findById(99).isEmpty());
    }

    @Test
    void findAllReturnsAllParticipants() {
        when(participantRepository.findAll())
                .thenReturn(List.of(individual, organization));

        List<Participant> result =
                participantService.findAll();

        assertEquals(2, result.size());
        assertEquals(individual, result.get(0));
        assertEquals(organization, result.get(1));
    }

    @Test
    void updateParticipantSuccessfully() {
        when(participantRepository.findByEmail(individual.getEmail()))
                .thenReturn(Optional.of(individual));

        when(participantRepository.update(individual))
                .thenReturn(true);

        assertTrue(participantService.updateParticipant(individual));

        verify(participantRepository).update(individual);
    }

    @Test
    void updateParticipantRejectsEmailUsedByAnotherParticipant() {
        Individual another = new Individual(
                2, "Another Person",
                "john@example.com", "0709999999"
        );

        when(participantRepository.findByEmail(individual.getEmail()))
                .thenReturn(Optional.of(another));

        assertThrows(IllegalArgumentException.class,
                () -> participantService.updateParticipant(individual));

        verify(participantRepository, never()).update(any());
    }

    @Test
    void updateParticipantAllowsKeepingOwnEmail() {
        when(participantRepository.findByEmail(individual.getEmail()))
                .thenReturn(Optional.of(individual));

        when(participantRepository.update(individual))
                .thenReturn(true);

        assertTrue(participantService.updateParticipant(individual));
    }

    @Test
    void updateParticipantRejectsInvalidEmail() {
        individual.setEmail("invalid-email");

        assertThrows(IllegalArgumentException.class,
                () -> participantService.updateParticipant(individual));

        verifyNoInteractions(participantRepository);
    }

    @Test
    void updateParticipantRejectsInvalidPhone() {
        individual.setPhone("invalid");

        assertThrows(IllegalArgumentException.class,
                () -> participantService.updateParticipant(individual));

        verifyNoInteractions(participantRepository);
    }

    @Test
    void deleteParticipantSuccessfully() {
        when(participantRepository.delete(1)).thenReturn(true);

        assertTrue(participantService.deleteParticipant(1));

        verify(participantRepository).delete(1);
    }

    @Test
    void deleteParticipantReturnsFalseWhenNotFound() {
        when(participantRepository.delete(99)).thenReturn(false);

        assertFalse(participantService.deleteParticipant(99));
    }
}
