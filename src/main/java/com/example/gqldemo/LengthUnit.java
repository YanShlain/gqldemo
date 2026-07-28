package com.example.gqldemo;

/**
 * A plain Java enum matching the schema's "LengthUnit" enum by name.
 *
 * Unlike Episode, this one is never stored in the database — it only ever
 * exists as a GraphQL *argument* on Starship.length(unit:). Spring for
 * GraphQL converts the incoming enum literal (e.g. "FOOT") straight into
 * this Java enum when it calls the @SchemaMapping method that resolves
 * that field (see StarWarsGraphQlController.length()).
 */
public enum LengthUnit {
    METER,
    FOOT
}
