package com.example.gqldemo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;

/**
 * One of the two concrete "Character" subtypes, matching the GraphQL
 * "Human" type (which "implements Character" in schema.graphqls).
 *
 * {@code @DiscriminatorValue("HUMAN")} tells Hibernate to write "HUMAN"
 * into the "character_type" column (see Character.java) for every row
 * saved through this class, and to only turn "HUMAN" rows back into Human
 * objects when reading — Droid rows are skipped/turned into Droid objects
 * instead, even though they live in the very same "characters" table.
 */
@Entity
@DiscriminatorValue("HUMAN")
public class Human extends Character {

    private Integer totalCredits;
    private String homePlanet; // the home planet of the human


    /**
     * Which starships this human has piloted/owned. A separate many-to-many
     * join table ("human_starships") is needed since one human can have
     * several starships, and — in principle — a starship could be shared
     * across humans.
     */
    @ManyToMany
    @JoinTable(
            name = "human_starships",
            joinColumns = @JoinColumn(name = "human_id"),
            inverseJoinColumns = @JoinColumn(name = "starship_id"))
    private List<Starship> starships = new ArrayList<>();

    public Human() {
    }

    /**
     * Overload for when the home planet isn't known — delegates to the
     * full constructor with homePlanet set to null (matching the schema's
     * "homePlanet: String" being optional; see schema.graphqls).
     */
    public Human(String name, Integer totalCredits) {
        this(name, totalCredits, null);
    }

    public Human(String name, Integer totalCredits, String homePlanet) {
        super(name);
        this.totalCredits = totalCredits;
        this.homePlanet = homePlanet;
    }

    public Integer getTotalCredits() {
        return totalCredits;
    }

    public void setTotalCredits(Integer totalCredits) {
        this.totalCredits = totalCredits;
    }

    public List<Starship> getStarships() {
        return starships;
    }

    public void setStarships(List<Starship> starships) {
        this.starships = starships;
    }

    public String getHomePlanet() {
        return homePlanet;
    }

    public void setHomePlanet(String homePlanet) {
        this.homePlanet = homePlanet;
    }
}
