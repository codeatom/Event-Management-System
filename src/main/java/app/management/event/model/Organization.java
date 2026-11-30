package app.management.event.model;

public class Organization extends Participant {

    private String representativeName;

    public Organization(long id, String name, String email,
                        String phone, String representativeName) {

        super(id, name, email, phone);
        this.representativeName = representativeName;
    }

    public String getRepresentativeName() {
        return representativeName;
    }

    public void setRepresentativeName(String representativeName) {
        this.representativeName = representativeName;
    }

    @Override
    public String getParticipantType() {
        return "ORGANIZATION";
    }

    @Override
    public String getDescription() {
        return "Organization: " + getName()
                + " | Representative: " + representativeName
                + " | Email: " + getEmail()
                + " | Phone: " + getPhone();
    }
}
