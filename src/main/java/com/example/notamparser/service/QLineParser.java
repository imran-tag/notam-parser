package com.example.notamparser.service;

import com.example.notamparser.model.QLine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the Q-line from an ICAO NOTAM text into a structured {@link QLine}.
 * <p>
 * Q-line format (ICAO Annex 15 / Doc 8126):
 * <pre>Q) FIR/QCODE/TRAFFIC/PURPOSE/SCOPE/LOWER/UPPER/COORDS</pre>
 *
 * <h3>Examples</h3>
 * <pre>Q) LSAS/QMXLC/IV/NBO/A/000/999/4722N00832E005</pre>
 * <pre>Q) EGTT/QFAXX/IV/NBO/AE/000/999/5130N00007W025</pre>
 */
@Slf4j
@Component
public class QLineParser {

    /**
     * Captures the 8 slash-delimited fields on the Q-line.
     * Allows surrounding whitespace and newlines inside the NOTAM block.
     */
    private static final Pattern Q_LINE_PATTERN = Pattern.compile(
            "Q\\)\\s*([A-Z]{4})/([A-Z]{5})/([A-Z]{1,2})/([A-Z]{1,5})/([A-Z]{1,3})/(\\d{3})/(\\d{3})/([\\dNSEW]+)",
            Pattern.CASE_INSENSITIVE
    );

    // ── Q-code lookup tables (ICAO Annex 15 Table B-4-1) ─────────────────

    private static final Map<String, String> SUBJECTS = Map.ofEntries(
            Map.entry("MA", "Minimum altitude"),
            Map.entry("MB", "Bearing facilities"),
            Map.entry("MC", "Communications facilities"),
            Map.entry("MG", "ILS / MLS"),
            Map.entry("MK", "TACAN / VORTAC"),
            Map.entry("MM", "Microwave landing system"),
            Map.entry("MN", "NDB"),
            Map.entry("MP", "DME"),
            Map.entry("MR", "RNAV facilities"),
            Map.entry("MS", "VOR"),
            Map.entry("MT", "TERMINAL"),
            Map.entry("MU", "GNSS"),
            Map.entry("MX", "Taxiway"),
            Map.entry("FA", "Aerodrome"),
            Map.entry("FB", "Braking conditions"),
            Map.entry("FC", "Ceiling"),
            Map.entry("FD", "Runway declared distances"),
            Map.entry("FE", "Aerodrome obstruction"),
            Map.entry("FF", "Fuel"),
            Map.entry("FG", "Ground movement control"),
            Map.entry("FH", "Helicopter facilities"),
            Map.entry("FI", "Aircraft de-icing"),
            Map.entry("FJ", "Arresting system"),
            Map.entry("FL", "Lighting"),
            Map.entry("FM", "Movement area"),
            Map.entry("FN", "Apron"),
            Map.entry("FO", "Aerodrome fire and rescue"),
            Map.entry("FP", "Parking area"),
            Map.entry("FR", "Runway"),
            Map.entry("FS", "Snow / ice removal"),
            Map.entry("FT", "Threshold"),
            Map.entry("FU", "Runway surface condition"),
            Map.entry("FW", "Wind direction indicator"),
            Map.entry("FX", "Stopway / clearway"),
            Map.entry("RA", "Airspace organisation"),
            Map.entry("RD", "Danger / restricted / prohibited area"),
            Map.entry("RE", "Enroute"),
            Map.entry("RO", "Obstacle"),
            Map.entry("RP", "Procedure"),
            Map.entry("RR", "Route"),
            Map.entry("RT", "Terminal routes"),
            Map.entry("RU", "Upper airspace"),
            Map.entry("RZ", "FIR / UIR"),
            Map.entry("SA", "Airspace"),
            Map.entry("SB", "Air traffic and VOLMET broadcasts"),
            Map.entry("SN", "Navigation warning"),
            Map.entry("SP", "NOTAM published")
    );

    private static final Map<String, String> CONDITIONS = Map.ofEntries(
            Map.entry("AC", "Withdrawn / closed"),
            Map.entry("AD", "Available"),
            Map.entry("AF", "Flight tested and commissioned"),
            Map.entry("AH", "Hours of operation changed"),
            Map.entry("AK", "Resumed normal operations"),
            Map.entry("AL", "Operative (but equipment reduced below normal capability)"),
            Map.entry("AM", "Military operation only"),
            Map.entry("AO", "Operational"),
            Map.entry("AP", "Available for prior permission only"),
            Map.entry("AR", "Available on request"),
            Map.entry("AS", "Unserviceable"),
            Map.entry("AU", "Not available (unserviceable)"),
            Map.entry("AW", "Submerged"),
            Map.entry("AX", "Previously promulgated, withdrawn"),
            Map.entry("CA", "Activated"),
            Map.entry("CC", "Completed"),
            Map.entry("CD", "Deactivated"),
            Map.entry("CE", "Erected"),
            Map.entry("CF", "Operating frequency changed"),
            Map.entry("CG", "Downgraded"),
            Map.entry("CH", "Changed"),
            Map.entry("CI", "Identification changed"),
            Map.entry("CL", "Realigned"),
            Map.entry("CM", "Displaced"),
            Map.entry("CN", "Cancelled"),
            Map.entry("CO", "Operating"),
            Map.entry("CP", "Operating on reduced power"),
            Map.entry("CR", "Temporarily replaced by"),
            Map.entry("CS", "Installed"),
            Map.entry("CT", "On test — do not use"),
            Map.entry("LC", "Closed"),
            Map.entry("LO", "Closed to IFR operations"),
            Map.entry("LV", "Closed to VFR operations"),
            Map.entry("LL", "Closed to all night operations"),
            Map.entry("LN", "Closed to night operations"),
            Map.entry("XX", "Plain language")
    );

    // ─────────────────────────────────────────────────────────────────────

    /**
     * Attempt to parse the Q-line from a raw NOTAM text.
     *
     * @param rawText full ICAO NOTAM text
     * @return populated {@link QLine}, or {@link Optional#empty()} if no Q-line found
     */
    public Optional<QLine> parse(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return Optional.empty();
        }

        Matcher m = Q_LINE_PATTERN.matcher(rawText);
        if (!m.find()) {
            log.debug("No parseable Q-line found in NOTAM text");
            return Optional.empty();
        }

        String fir        = m.group(1).toUpperCase();
        String qCode      = m.group(2).toUpperCase();
        String traffic    = m.group(3).toUpperCase();
        String purpose    = m.group(4).toUpperCase();
        String scope      = m.group(5).toUpperCase();
        String coords     = m.group(8).toUpperCase();

        int lowerFl = parseFlightLevel(m.group(6));
        int upperFl = parseFlightLevel(m.group(7));

        // Q-code is 5 chars: Q + 2-letter subject + 2-letter condition
        // e.g. "QMXLC" → subject="MX", condition="LC"
        String subjectCode   = qCode.length() >= 5 ? qCode.substring(1, 3) : "";
        String conditionCode = qCode.length() >= 5 ? qCode.substring(3, 5) : "";

        return Optional.of(QLine.builder()
                .fir(fir)
                .qCode(qCode)
                .subject(SUBJECTS.getOrDefault(subjectCode, "Unknown (" + subjectCode + ")"))
                .condition(CONDITIONS.getOrDefault(conditionCode, "Unknown (" + conditionCode + ")"))
                .traffic(traffic)
                .purpose(purpose)
                .scope(scope)
                .lowerFl(lowerFl)
                .upperFl(upperFl)
                .coordinates(coords)
                .build());
    }

    private int parseFlightLevel(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
