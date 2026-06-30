package com.eventreg.model;

/**
 * Class representing a participant.
 * Extends the Person class to demonstrate inheritance.
 */
public class Participant extends Person {
    private int id;
    private int age;

    public Participant(int id, String name, String email, String phone, int age) {
        super(name, email, phone);
        this.id = id;
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}
