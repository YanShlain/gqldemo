package com.example.gqldemo;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Queries the same "characters" table as CharacterRepository, but scoped
 * to Human rows only — Hibernate automatically adds
 * "WHERE character_type = 'HUMAN'" to every query issued through this
 * repository, since it's declared as a JpaRepository<Human, ...>.
 */
public interface HumanRepository extends JpaRepository<Human, Long> {
}
