package com.example.gqldemo;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * The other concrete "Character" subtype, matching the GraphQL "Droid"
 * type. See Human.java and Character.java for the full explanation of how
 * single-table inheritance and the discriminator column work — this class
 * follows exactly the same pattern, just with "DROID" as its discriminator
 * value and a different extra field.
 */
@Entity
@DiscriminatorValue("DROID")
public class Droid extends Character {

    private String primaryFunction;

    public Droid() {
    }

    public Droid(String name, String primaryFunction) {
        super(name);
        this.primaryFunction = primaryFunction;
    }

    public String getPrimaryFunction() {
        return primaryFunction;
    }

    public void setPrimaryFunction(String primaryFunction) {
        this.primaryFunction = primaryFunction;
    }
}
