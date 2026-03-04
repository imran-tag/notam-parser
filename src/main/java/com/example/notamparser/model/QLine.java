package com.example.notamparser.model;

import lombok.Builder;
import lombok.Value;

/**
 * Structured representation of a NOTAM Q-line.
 * <p>
 * The Q-line is the machine-readable index line present in every ICAO NOTAM.
 * Raw format: {@code Q) FIR/QCODE/TRAFFIC/PURPOSE/SCOPE/LOWER/UPPER/COORDS}
 * <p>
 * Example:
 * <pre>Q) LSAS/QMXLC/IV/NBO/A/000/999/4722N00832E025</pre>
 * <ul>
 *   <li>FIR       = LSAS  — Flight Information Region (Switzerland)</li>
 *   <li>QCODE     = QMXLC — Subject (MX=taxiway) + Condition (LC=closed)</li>
 *   <li>TRAFFIC   = IV    — IFR and VFR</li>
 *   <li>PURPOSE   = NBO   — Immediate attention, briefing, checklist</li>
 *   <li>SCOPE     = A     — Aerodrome</li>
 *   <li>LOWER     = 000   — Lower flight level (FL000)</li>
 *   <li>UPPER     = 999   — Upper flight level (FL999)</li>
 *   <li>COORDS    = 4722N00832E025 — Centre point + radius in NM</li>
 * </ul>
 *
 * QCODE reference: ICAO Annex 15 / PANSAIM Doc 8126
 */
@Value
@Builder
public class QLine {

    /** Flight Information Region code, e.g. "LSAS", "KZLA". */
    String fir;

    /**
     * Full 5-letter Q-code, e.g. "QMXLC".
     * First two letters after Q = subject; last two = condition.
     */
    String qCode;

    /** Human-readable subject derived from the Q-code subject letters. */
    String subject;

    /** Human-readable condition derived from the Q-code condition letters. */
    String condition;

    /** Traffic type: "IV"=IFR+VFR, "I"=IFR only, "V"=VFR only, "K"=checklist. */
    String traffic;

    /** Purpose codes: combination of N, B, O, M, K letters. */
    String purpose;

    /**
     * Scope: "A"=Aerodrome, "E"=En-route, "W"=Nav warning, "AE", "AW", "EW", "AEW".
     */
    String scope;

    /** Lower flight level limit (integer, e.g. 0 = FL000). */
    int lowerFl;

    /** Upper flight level limit (integer, e.g. 660 = FL660). */
    int upperFl;

    /** Raw coordinate string, e.g. "4722N00832E025". */
    String coordinates;
}
