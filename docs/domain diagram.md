# Event Management System 

## Domain Diagram (Mermaid)

```mermaid

classDiagram
    direction TB

    class User {
        User ID
        Username
        Password
        Role
    }

    class Participant {
        Participant ID
        name
        email
        phone
    }

    class Individual {
        Individual
    }

    class Organization {
        Organization
        Representative Name
    }

    class Event {
        Event ID
        Title
        Description
        Start Time
        End Time
        Location
        Capacity
        Event Status
    }

    class Invitation {
        Invitation ID
        Invitation Date
        Invitation Status
    }

    class UserRole {
        SUPER_ADMIN
        ADMIN
        PARTICIPANT
    }

    class EventStatus {
        UPCOMING
        CANCELLED
        COMPLETED
    }

    class InvitationStatus {
        PENDING
        ACCEPTED
        DECLINED
    }

    Participant <|-- Individual
    Participant <|-- Organization

    User --> UserRole : has role

    Event --> EventStatus : has status
    Invitation --> InvitationStatus : has status

    User "0..1" --> "0..1" Participant : linked account
    User "1" --> "0..*" Event : creates
    Event "1" *-- "0..*" Invitation : contains
    Participant "1" --> "0..*" Invitation : receives