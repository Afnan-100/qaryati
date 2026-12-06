package ps.qaryati.village.domain;

/**
 * Status of a village record.
 *
 * Lifecycle:
 *   DRAFT → PUBLISHED → VERIFIED
 *                    ↘ ARCHIVED
 */
public enum VillageStatus {

    /** Created but not yet reviewed. Not visible in public API. */
    DRAFT,

    /** Published and visible to public API. */
    PUBLISHED,

    /** Verified by a trusted source or verifier. */
    VERIFIED,

    /** Archived - kept for history but not active. */
    ARCHIVED
}