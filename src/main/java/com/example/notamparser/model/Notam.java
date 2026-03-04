package com.example.notamparser.model;

import lombok.Builder;
import lombok.Value;

/**
 * Parsed, structured representation of a single NOTAM.
 * <p>
 * This is the domain model returned by the service layer and serialised
 * to JSON in the REST response.  Raw FAA DTOs are mapped into this class
 * by {@code NotamService}.
 */
@Value
@Builder
public class Notam {

    // ── Identity ──────────────────────────────────────────────────────────

    /** NOTAM number, e.g. "A0042/24". */
    String number;

    /** NOTAM type: NEW, REPLACE, or CANCEL. */
    NotamType type;

    /** ICAO location the NOTAM applies to, e.g. "LSZH". */
    String location;

    // ── Validity window ───────────────────────────────────────────────────

    /** Effective from (UTC), ISO-8601 string. */
    String effectiveStart;

    /** Effective until (UTC), ISO-8601 string. Null if permanent (PERM). */
    String effectiveEnd;

    // ── Parsed Q-line ─────────────────────────────────────────────────────

    /**
     * Structured Q-line data.  Null if the NOTAM text does not contain a
     * parseable Q-line (e.g. some legacy US domestic NOTAMs).
     */
    QLine qLine;

    // ── Free-text fields ──────────────────────────────────────────────────

    /**
     * The E-field: the human-readable body of the NOTAM.
     * Example: "RWY 16/34 CLSD DUE WIP."
     */
    String body;

    /** Full raw ICAO message text, preserved for reference. */
    String rawText;
}
