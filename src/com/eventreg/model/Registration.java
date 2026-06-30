package com.eventreg.model;

/**
 * Class representing a Registration.
 * Associates a Participant with an Event.
 */
public class Registration {
    private String registrationId;
    private Participant participant;
    private Event event;
    private String registrationDate;

    public Registration(String registrationId, Participant participant, Event event, String registrationDate) {
        this.registrationId = registrationId;
        this.participant = participant;
        this.event = event;
        this.registrationDate = registrationDate;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String registrationId) {
        this.registrationId = registrationId;
    }

    public Participant getParticipant() {
        return participant;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }
}
