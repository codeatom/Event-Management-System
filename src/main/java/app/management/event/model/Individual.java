package app.management.event.model;

public class Individual extends Participant {

    public Individual(long id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override
    public String getParticipantType() {
        return "INDIVIDUAL";
    }

    @Override
    public String getDescription() {
        return "Individual: " + getName()
                + " | Email: " + getEmail()
                + " | Phone: " + getPhone();
    }
}
