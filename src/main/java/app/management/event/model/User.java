package app.management.event.model;

/**
 * Represents an application login account.
 *
 * A user can be a super administrator, administrator,
 * or participant.
 */
public class User {
    private long id;
    private String username;
    private String passwordHash;
    private UserRole role;
    private Long participantId;

    public User(
            long id,
            String username,
            String passwordHash,
            UserRole role,
            Long participantId) {

        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.participantId = participantId;

        validate();
    }

    public void validate() {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be empty.");
        }

        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null.");
        }

        if (role == UserRole.PARTICIPANT && participantId == null) {
            throw new IllegalArgumentException("Participant accounts must be linked to a participant.");
        }

        if (role != UserRole.PARTICIPANT && participantId != null) {
            throw new IllegalArgumentException("Administrator accounts cannot be linked to participants.");
        }
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public Long getParticipantId() {
        return participantId;
    }

    public void setUsername(String username) {
        this.username = username;
        validate();
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        validate();
    }

    public void setRole(UserRole role) {
        this.role = role;
        validate();
    }

    public void setParticipantId(Long participantId) {
        this.participantId = participantId;
        validate();
    }

    public boolean isSuperAdmin() {
        return role == UserRole.SUPER_ADMIN;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN || role == UserRole.SUPER_ADMIN;
    }
}
