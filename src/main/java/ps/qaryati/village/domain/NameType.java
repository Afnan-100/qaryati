package ps.qaryati.village.domain;

/**
 * Classification of a village name.
 */
public enum NameType {

    /** Current, commonly used name. */
    CURRENT,

    /** Former official name. */
    FORMER,

    /** Alternative spelling or variant. */
    ALTERNATIVE,

    /** Transliteration (Latin script representation). */
    TRANSLITERATION,

    /** Historical name (e.g., Ottoman era). */
    HISTORICAL
}