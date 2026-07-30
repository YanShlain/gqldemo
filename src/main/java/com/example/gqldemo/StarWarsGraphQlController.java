package com.example.gqldemo;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

/**
 * Connects the Star Wars GraphQL schema (schema.graphqls) to real Java
 * code. Each @QueryMapping/@MutationMapping method handles one field on
 * the schema's Query/Mutation type; the @SchemaMapping method near the
 * bottom handles one field (Starship.length) that isn't on Query or
 * Mutation at all — see its Javadoc for why it needs special handling.
 */
@Controller
public class StarWarsGraphQlController {

    private final CharacterRepository characterRepository;
    private final HumanRepository humanRepository;
    private final DroidRepository droidRepository;
    private final StarshipRepository starshipRepository;

    public StarWarsGraphQlController(
            CharacterRepository characterRepository,
            HumanRepository humanRepository,
            DroidRepository droidRepository,
            StarshipRepository starshipRepository) {
        this.characterRepository = characterRepository;
        this.humanRepository = humanRepository;
        this.droidRepository = droidRepository;
        this.starshipRepository = starshipRepository;
    }

    /**
     * Handles "hero(episode: Episode): Character". This mirrors the
     * behavior from the original GraphQL.org tutorial: asking for the hero
     * of the EMPIRE episode returns Luke Skywalker (the trilogy's central
     * character in that film); asking for any other episode — or no
     * episode at all, since the argument is optional — returns R2-D2.
     *
     * The return type is the "Character" interface, not a concrete Human
     * or Droid, so both branches below are valid returns even though they
     * come from different repositories.
     */
    @QueryMapping
    public Character hero(@Argument Episode episode) {
        if (episode == Episode.EMPIRE) {
            return characterRepository.findByName("Luke Skywalker").orElse(null);
        }
        return characterRepository.findByName("R2-D2").orElse(null);
    }

    @QueryMapping
    public Human human(@Argument Long id) {
        return humanRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public Droid droid(@Argument Long id) {
        return droidRepository.findById(id).orElse(null);
    }

    /**
     * Returns every character (both Humans and Droids). Spring for GraphQL
     * figures out, for each object in this mixed list, whether to describe
     * it to the client as a "Human" or a "Droid" by matching the Java
     * object's runtime class name against the schema's type names — which
     * is exactly why those classes are named Human/Droid/Character to
     * match the schema 1:1 (see Character.java's Javadoc for more on this).
     */
    @QueryMapping
    public List<Character> characters() {
        return characterRepository.findAll();
    }

    @QueryMapping
    public List<Human> humans() {
        return humanRepository.findAll();
    }

    @QueryMapping
    public List<Droid> droids() {
        return droidRepository.findAll();
    }

    @QueryMapping
    public List<Starship> starships() {
        return starshipRepository.findAll();
    }

    @QueryMapping
    public Droid droidByName(@Argument String name) {
        return droidRepository.findByName(name).orElse(null);
    }


    /**
     * Handles "Starship.length(unit: LengthUnit = METER): Float" —
     * {@code @SchemaMapping(typeName = "Starship", field = "length")}
     * tells Spring for GraphQL "this method resolves the 'length' field on
     * the 'Starship' type", instead of the usual @QueryMapping/
     * @MutationMapping (which are only for fields on Query/Mutation).
     *
     * This can't be a plain "getLength()" getter on Starship because the
     * field takes an argument: the first parameter here (the Starship
     * itself) is bound automatically to whichever Starship object is being
     * resolved, and @Argument LengthUnit unit is bound from the GraphQL
     * argument the client supplied (or METER, the schema's default, if
     * they didn't specify one).
     */
    @SchemaMapping(typeName = "Starship", field = "length")
    public Float length(Starship starship, @Argument LengthUnit unit) {
        Double meters = starship.getLengthMeters();
        if (meters == null) {
            return null;
        }
        if (unit == LengthUnit.FOOT) {
            // 1 meter = 3.28084 feet.
            return (float) (meters * 3.28084);
        }
        return meters.floatValue();
    }

    @MutationMapping
    public Human createHuman(@Argument String name, @Argument Integer totalCredits, @Argument String homePlanet) {
        // homePlanet is optional in the schema (no "!"), so Spring for GraphQL
        // passes null here when the client omits it — the 3-arg Human
        // constructor handles that directly, no extra null-check needed.
        return humanRepository.save(new Human(name, totalCredits, homePlanet));
    }

    @MutationMapping
    public Droid createDroid(@Argument String name, @Argument String primaryFunction) {
        return droidRepository.save(new Droid(name, primaryFunction));
    }



    @MutationMapping
    public Boolean deleteHuman(@Argument Long id) {
        if (humanRepository.existsById(id)) {
            humanRepository.deleteById(id);
            return true;   
        }
        return false;
    }
}
