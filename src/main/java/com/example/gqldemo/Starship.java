package com.example.gqldemo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * A JPA entity for the GraphQL "Starship" type. It gets its own ordinary
 * table (Hibernate's default name "starship" is fine here — unlike
 * Character, there's no Postgres builtin type named "starship" to worry
 * about colliding with).
 *
 * Note there is deliberately no "getLength()" getter here. In the schema,
 * "length" takes an argument (length(unit: LengthUnit = METER): Float), and
 * Spring for GraphQL can only auto-map *argument-less* fields straight to a
 * matching getter. A field with an argument needs a dedicated resolver
 * method instead — see StarWarsGraphQlController.length(), which reads
 * lengthMeters below and converts it to whichever unit was requested.
 */
@Entity
public class Starship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    /**
     * The canonical stored value, always in meters. Keeping one canonical
     * unit in the database (rather than, say, a separate lengthFeet
     * column) means there's only ever one number to keep consistent —
     * any other unit is just a conversion away, computed on read.
     */
    private Double lengthMeters;

    public Starship() {
    }

    public Starship(String name, Double lengthMeters) {
        this.name = name;
        this.lengthMeters = lengthMeters;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getLengthMeters() {
        return lengthMeters;
    }

    public void setLengthMeters(Double lengthMeters) {
        this.lengthMeters = lengthMeters;
    }
}
