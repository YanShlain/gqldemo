package com.example.gqldemo;

/**
 * A plain Java enum — no JPA or GraphQL annotations needed here at all.
 *
 * Spring for GraphQL automatically maps this to the schema's "Episode"
 * enum by matching names: the GraphQL value "NEWHOPE" corresponds to
 * Episode.NEWHOPE, and so on. As long as the names match, there's nothing
 * else to wire up.
 *
 * It's also used as a plain JPA-mapped value inside Character.appearsIn
 * (see the @Enumerated(EnumType.STRING) field there), so the same enum
 * serves both the GraphQL layer and the database layer.
 */
public enum Episode {
    NEWHOPE,
    EMPIRE,
    JEDI
}
