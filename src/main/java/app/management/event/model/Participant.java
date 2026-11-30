package app.management.event.model;

public abstract class Participant {

    private long id;
    private String name;
    private String email;
    private String phone;

    protected Participant(long id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public abstract String getParticipantType();

    public abstract String getDescription();

    @Override
    public String toString() {
        return getDescription();
    }
}
