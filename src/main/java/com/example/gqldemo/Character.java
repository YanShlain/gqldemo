package com.example.gqldemo;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

/**
 * The shared base of Human and Droid, mirroring the GraphQL "Character"
 * interface in schema.graphqls: every field declared here is one every
 * implementing type must also have.
 *
 * Two deliberate, slightly unusual naming/mapping choices worth explaining:
 *
 * 1. This class is named "Character" (matching the GraphQL interface name
 *    exactly) rather than something like "StarWarsCharacter". That's what
 *    lets Spring for GraphQL's default type-resolution logic figure out,
 *    for any given Java object, which concrete GraphQL type it corresponds
 *    to (Human or Droid) — it does this by matching the Java class's
 *    simple name to a schema type name, so naming things identically means
 *    zero custom resolver code is needed. The cost: within this file (and
 *    anywhere else in this package), "Character" now refers to *this*
 *    class, shadowing java.lang.Character. That's harmless here since we
 *    never need the built-in Character (the char-wrapper) type in this
 *    codebase, but it's worth knowing why the name was chosen deliberately.
 *
 * 2. {@code @Table(name = "characters")} sets an explicit (plural) table
 *    name. Without it, Hibernate would default to the lowercase class name
 *    "character" — which collides with Postgres's own builtin type named
 *    "character" (an alias for CHAR(n)). Naming the table "characters"
 *    sidesteps that entirely.
 *
 * {@code @Inheritance(strategy = InheritanceType.SINGLE_TABLE)} tells
 * Hibernate to store Character, Human, and Droid rows all in this one
 * "characters" table (Human/Droid-only columns are simply left NULL on
 * rows of the other type). {@code @DiscriminatorColumn} adds a
 * "character_type" column Hibernate uses internally to remember, and later
 * recognize, which concrete subclass each row belongs to.
 */
@Entity
@Table(name = "characters")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "character_type")
public abstract class Character {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    /**
     * A character's friends are themselves characters — a self-referential
     * many-to-many relationship. {@code @JoinTable} spells out the join
     * table by hand ("character_friends") with two columns pointing back
     * into the same "characters" table: "character_id" (this side) and
     * "friend_id" (the other side).
     *
     * This relationship is NOT marked as bidirectional (no "mappedBy"), so
     * Hibernate treats each row in the join table as one-directional: if
     * Luke has Leia in his friends list, that alone does NOT make Luke
     * appear in Leia's friends list. StarWarsDataSeeder deliberately adds
     * both directions for every friendship so "friends" behaves the way
     * you'd naturally expect when querying either character.
     */
    @ManyToMany
    @JoinTable(
            name = "character_friends",
            joinColumns = @JoinColumn(name = "character_id"),
            inverseJoinColumns = @JoinColumn(name = "friend_id"))
    private List<Character> friends = new ArrayList<>();

    /**
     * {@code @ElementCollection} is for a collection of simple values (or,
     * as here, enum values) rather than related entities — it needs its
     * own backing table ({@code @CollectionTable}), since a plain column
     * can't hold a variable-length list. {@code @Enumerated(EnumType.STRING)}
     * stores each episode as its readable name ("NEWHOPE") rather than its
     * ordinal position (0, 1, 2) — safer if the Episode enum's declaration
     * order ever changes later.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "character_appears_in", joinColumns = @JoinColumn(name = "character_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "episode")
    private List<Episode> appearsIn = new ArrayList<>();

    /**
     * JPA requires a no-argument constructor so Hibernate can create empty
     * instances internally and fill in the fields via reflection when
     * loading rows from the database.
     */
    protected Character() {
    }

    protected Character(String name) {
        this.name = name;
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

    public List<Character> getFriends() {
        return friends;
    }

    public void setFriends(List<Character> friends) {
        this.friends = friends;
    }

    public List<Episode> getAppearsIn() {
        return appearsIn;
    }

    public void setAppearsIn(List<Episode> appearsIn) {
        this.appearsIn = appearsIn;
    }
}
