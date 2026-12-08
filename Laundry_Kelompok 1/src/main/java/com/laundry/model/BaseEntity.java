package com.laundry.model;

/**
 * Superclass abstrak untuk menerapkan konsep OOP (Inheritance & Polymorphism).
 */
public abstract class BaseEntity {
    protected int id;

    public BaseEntity() {
    }

    public BaseEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public abstract String getRingkasan();
}
