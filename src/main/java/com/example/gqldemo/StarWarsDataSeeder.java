package com.example.gqldemo;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Populates the database with the classic tutorial cast (Luke, Leia, Han,
 * R2-D2, C-3PO, and their starships) the first time the app starts up
 * against an empty database, so there's real, multi-row data to practice
 * GraphQL queries against immediately.
 *
 * {@code CommandLineRunner} is a Spring Boot interface for "run this code
 * once, right after the application has finished starting up". Any bean
 * implementing it (this class is a bean thanks to {@code @Component}) has
 * its run() method called automatically — nothing else needs to invoke it.
 */
@Component
public class StarWarsDataSeeder implements CommandLineRunner {

    private final CharacterRepository characterRepository;
    private final HumanRepository humanRepository;
    private final DroidRepository droidRepository;
    private final StarshipRepository starshipRepository;

    public StarWarsDataSeeder(
            CharacterRepository characterRepository,
            HumanRepository humanRepository,
            DroidRepository droidRepository,
            StarshipRepository starshipRepository) {
        this.characterRepository = characterRepository;
        this.humanRepository = humanRepository;
        this.droidRepository = droidRepository;
        this.starshipRepository = starshipRepository;
    }

    @Override
    public void run(String... args) {
        // ddl-auto: update never drops or empties existing tables, so
        // without this guard, every app restart would insert the whole
        // cast again, duplicating rows. Checking count() == 0 makes
        // seeding a one-time, idempotent operation.
        if (characterRepository.count() > 0) {
            return;
        }

        // --- Step 1: create Humans and Droids first, with no friends or
        // starships wired up yet, and save them so Postgres assigns each
        // one a real id. Both sides of a many-to-many join-table row must
        // already exist in the database before the relationship itself can
        // be persisted, so friends/starships have to be a separate step
        // that happens after everyone already has an id (see Step 3).
        Human luke = humanRepository.save(new Human("Luke Skywalker", 10, "Tatooine"));
        Human leia = humanRepository.save(new Human("Leia Organa", 5000, "Alderaan"));
        Human han = humanRepository.save(new Human("Han Solo", 5000, "Corellia"));
        Droid r2d2 = droidRepository.save(new Droid("R2-D2", "Astromech"));
        Droid c3po = droidRepository.save(new Droid("C-3PO", "Protocol"));

        luke.setAppearsIn(List.of(Episode.NEWHOPE, Episode.EMPIRE, Episode.JEDI));
        leia.setAppearsIn(List.of(Episode.NEWHOPE, Episode.EMPIRE, Episode.JEDI));
        han.setAppearsIn(List.of(Episode.NEWHOPE, Episode.EMPIRE, Episode.JEDI));
        r2d2.setAppearsIn(List.of(Episode.NEWHOPE, Episode.EMPIRE, Episode.JEDI));
        c3po.setAppearsIn(List.of(Episode.NEWHOPE, Episode.EMPIRE, Episode.JEDI));

        // --- Step 2: create the starships.
        Starship xwing = starshipRepository.save(new Starship("X-Wing", 12.5));
        Starship falcon = starshipRepository.save(new Starship("Millennium Falcon", 34.75));

        // --- Step 3: now that everyone has an id, wire up the
        // relationships between the already-saved objects.
        //
        // The Character.friends relationship isn't marked bidirectional
        // (see Character.java's Javadoc), so each friendship is added to
        // BOTH characters' lists explicitly below — otherwise, e.g., Luke
        // would show Leia as a friend, but Leia's own friends list
        // wouldn't show Luke back.
        luke.setFriends(List.of(leia, han, r2d2, c3po));
        leia.setFriends(List.of(luke, han, r2d2, c3po));
        han.setFriends(List.of(luke, leia, r2d2, c3po));
        r2d2.setFriends(List.of(luke, leia, han, c3po));
        c3po.setFriends(List.of(luke, leia, han, r2d2));

        luke.setStarships(List.of(xwing));
        han.setStarships(List.of(falcon));

        // save() again to flush the friends/starships join-table rows —
        // the earlier save() calls only wrote the basic Human/Droid rows.
        humanRepository.save(luke);
        humanRepository.save(leia);
        humanRepository.save(han);
        droidRepository.save(r2d2);
        droidRepository.save(c3po);
    }
}
