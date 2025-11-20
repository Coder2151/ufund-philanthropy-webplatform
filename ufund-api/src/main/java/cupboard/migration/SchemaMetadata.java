package cupboard.migration;

/**
 * Simple holder for recording an in-app schema version.
 *
 * This is intentionally minimal; we only log the version and
 * run idempotent migrations at startup.
 *
 * @author Aarush Shetty
 * @version 1.0
 */
public final class SchemaMetadata {
    private SchemaMetadata() { }

    /**Increment when you add a new migration step. */
    public static final int SCHEMA_VERSION = 2; // v1 -> baseline, v2 -> adds categories/priority/neededBy
}
