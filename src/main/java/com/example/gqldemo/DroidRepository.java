package com.example.gqldemo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Same idea as HumanRepository, scoped to Droid rows
 * ("WHERE character_type = 'DROID'") instead.
 */
public interface DroidRepository extends JpaRepository<Droid, Long> {

    public Optional<Droid> findByName(String name);

}
