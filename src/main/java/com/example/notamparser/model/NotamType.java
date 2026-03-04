package com.example.notamparser.model;

/**
 * NOTAM type codes as defined in ICAO Annex 15.
 */
public enum NotamType {

    /** New NOTAM — no previous NOTAM is replaced. */
    NEW,

    /** Replacement NOTAM — supersedes a previously issued NOTAM. */
    REPLACE,

    /** Cancellation NOTAM — cancels a previously issued NOTAM. */
    CANCEL,

    /** Type could not be determined from the raw text. */
    UNKNOWN;

    /**
     * Map the single-letter FAA type code to the enum value.
     *
     * @param code "N", "R", "C", or null
     * @return corresponding enum constant
     */
    public static NotamType fromCode(String code) {
        if (code == null) return UNKNOWN;
        return switch (code.trim().toUpperCase()) {
            case "N" -> NEW;
            case "R" -> REPLACE;
            case "C" -> CANCEL;
            default  -> UNKNOWN;
        };
    }
}
