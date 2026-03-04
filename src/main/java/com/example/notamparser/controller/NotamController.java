package com.example.notamparser.controller;

import com.example.notamparser.model.Notam;
import com.example.notamparser.service.NotamService;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller exposing the NOTAM parsing endpoints.
 *
 * <pre>
 * GET /api/notams/{icaoCode}               — all NOTAMs for an airport
 * GET /api/notams/{icaoCode}?subject=FR    — NOTAMs filtered by Q-code subject
 * GET /api/notams/{icaoCode}/summary       — plain-text summary
 * </pre>
 *
 * Example requests:
 * <pre>
 * curl http://localhost:8080/api/notams/LSZH
 * curl http://localhost:8080/api/notams/KLAX?subject=FR
 * curl http://localhost:8080/api/notams/EGLL/summary
 * </pre>
 */
@RestController
@RequestMapping("/api/notams")
@Validated
@RequiredArgsConstructor
public class NotamController {

    private final NotamService notamService;

    /**
     * Return all active NOTAMs for the given ICAO airport code.
     * Optionally filter by Q-code subject (2-letter code, e.g. "FR" for runway).
     *
     * @param icaoCode 4-letter ICAO location indicator
     * @param subject  optional 2-letter Q-code subject filter
     * @return JSON array of parsed NOTAMs
     */
    @GetMapping("/{icaoCode}")
    public ResponseEntity<List<Notam>> getNotams(
            @PathVariable
            @Pattern(regexp = "[A-Za-z]{4}", message = "ICAO code must be exactly 4 letters")
            String icaoCode,

            @RequestParam(required = false)
            @Size(min = 2, max = 2, message = "Subject filter must be exactly 2 letters")
            String subject) {

        List<Notam> notams = subject != null
                ? notamService.getNotamsBySubject(icaoCode, subject)
                : notamService.getNotams(icaoCode);

        return ResponseEntity.ok(notams);
    }

    /**
     * Return a lightweight plain-text summary: one line per NOTAM showing
     * the number, location, and the first 80 characters of the body.
     *
     * @param icaoCode 4-letter ICAO location indicator
     * @return JSON object with a "summary" field and "count"
     */
    @GetMapping("/{icaoCode}/summary")
    public ResponseEntity<Map<String, Object>> getSummary(
            @PathVariable
            @Pattern(regexp = "[A-Za-z]{4}", message = "ICAO code must be exactly 4 letters")
            String icaoCode) {

        List<Notam> notams = notamService.getNotams(icaoCode);

        StringBuilder sb = new StringBuilder();
        for (Notam n : notams) {
            String truncated = n.getBody() != null && n.getBody().length() > 80
                    ? n.getBody().substring(0, 80) + "…"
                    : n.getBody();
            sb.append(String.format("[%s] %-6s  %s%n",
                    n.getLocation(),
                    n.getNumber() != null ? n.getNumber() : "?",
                    truncated));
        }

        return ResponseEntity.ok(Map.of(
                "icaoCode", icaoCode.toUpperCase(),
                "count", notams.size(),
                "summary", sb.toString()
        ));
    }
}
