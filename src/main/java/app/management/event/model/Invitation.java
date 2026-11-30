package app.management.event.model;

import java.time.LocalDateTime;

public class Invitation {
    private long id;
    private Event event;
    private Participant participant;
    private InvitationStatus status;
    private LocalDateTime invitedAt;

    public Invitation(long id, Event event,
                      Participant participant,
                      InvitationStatus status,
                      LocalDateTime invitedAt) {

        this.id = id;
        this.event = event;
        this.participant = participant;
        this.status = status;
        this.invitedAt = invitedAt;
    }

    public long getId() {
        return id;
    }

    public Event getEvent() {
        return event;
    }

    public Participant getParticipant() {
        return participant;
    }

    public InvitationStatus getStatus() {
        return status;
    }

    public LocalDateTime getInvitedAt() {
        return invitedAt;
    }

    public void setStatus(InvitationStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Invitation ID: " + id
                + "\nEvent: " + event.getTitle()
                + "\nParticipant: " + participant.getName()
                + "\nStatus: " + status
                + "\nInvited at: " + invitedAt;
    }
}
