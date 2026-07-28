package com.example.gqldemo;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Plain repository for the "starship" table — no inheritance involved
 * here, unlike Character/Human/Droid.
 */
public interface StarshipRepository extends JpaRepository<Starship, Long> {
}
