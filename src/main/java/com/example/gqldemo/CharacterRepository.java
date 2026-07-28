package com.example.gqldemo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Queries across the whole "characters" table — both Human and Droid rows.
 * Because Character/Human/Droid use single-table inheritance (see
 * Character.java), Hibernate reads the "character_type" discriminator
 * column on each row and hands back a real Human or Droid object
 * automatically; this repository never has to know which one it's dealing
 * with.
 */
public interface CharacterRepository extends JpaRepository<Character, Long> {

    /**
     * A derived query method, used by StarWarsGraphQlController's "hero"
     * resolver to look up "Luke Skywalker" or "R2-D2" by name rather than
     * by a hardcoded database id (ids are assigned by Postgres at seed
     * time, so they aren't known in advance).
     */
    Optional<Character> findByName(String name);
}
