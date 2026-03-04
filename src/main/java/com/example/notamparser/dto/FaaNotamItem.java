package com.example.notamparser.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * A single NOTAM item as returned by the FAA NOTAM Search API.
 * <p>
 * The {@code properties} object inside each GeoJSON feature contains the
 * fields we care about.  We map only what we need; unknown keys are ignored.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FaaNotamItem {

    /** Unique FAA system identifier. */
    @JsonProperty("id")
    private String id;

    /**
     * The full ICAO-format NOTAM text, e.g.:
     * <pre>
     * (A0001/24 NOTAMN
     * Q) KZLA/QMXLC/IV/NBO/A/000/999/3404N11825W005
     * A) KLAX
     * B) 2401010000
     * C) 2412312359
     * E) RWY 24L/06R CLSD)
     * </pre>
     */
    @JsonProperty("icaoMessage")
    private String icaoMessage;

    /** Human-readable summary (traditional US format). */
    @JsonProperty("traditionalMessage")
    private String traditionalMessage;

    /** ICAO location indicator this NOTAM applies to (e.g. "KLAX"). */
    @JsonProperty("location")
    private String location;

    /** NOTAM classification: NOTAM, SNOWTAM, ASHTAM, PIREP … */
    @JsonProperty("classification")
    private String classification;

    /** Effective start in UTC ISO-8601 string. */
    @JsonProperty("effectiveStart")
    private String effectiveStart;

    /** Effective end / expiry in UTC ISO-8601 string. */
    @JsonProperty("effectiveEnd")
    private String effectiveEnd;

    /** NOTAM type code: N = new, R = replace, C = cancel. */
    @JsonProperty("type")
    private String type;
}
