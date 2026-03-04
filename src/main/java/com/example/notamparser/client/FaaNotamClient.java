package com.example.notamparser.client;

import com.example.notamparser.dto.FaaNotamItem;
import com.example.notamparser.dto.FaaNotamResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;

/**
 * HTTP client for the FAA NOTAM Search API.
 * <p>
 * Base URL : https://api.faa.gov/notamSearch/api
 * No API key is required for read-only queries.
 * Rate limit: ~100 requests / minute (unauthenticated).
 * <p>
 * Docs: https://api.faa.gov/notamSearch/swagger-ui/index.html
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FaaNotamClient {

    private final RestTemplate restTemplate;

    @Value("${notam.faa.base-url}")
    private String baseUrl;

    @Value("${notam.faa.page-size:50}")
    private int pageSize;

    /**
     * Fetch all active NOTAMs for a given ICAO location indicator.
     *
     * @param icaoCode 4-letter ICAO airport/FIR code, e.g. "LSZH" (Zurich)
     * @return list of raw NOTAM items; empty list on error
     */
    public List<FaaNotamItem> fetchNotams(String icaoCode) {
        String uri = UriComponentsBuilder.fromHttpUrl(baseUrl + "/notams")
                .queryParam("icaoLocation", icaoCode.toUpperCase())
                .queryParam("pageSize", pageSize)
                .queryParam("pageNum", 0)
                .toUriString();

        log.info("Fetching NOTAMs for {} → {}", icaoCode, uri);

        try {
            FaaNotamResponse response = restTemplate.getForObject(uri, FaaNotamResponse.class);
            if (response == null || response.getItems() == null) {
                log.warn("Empty response for ICAO code: {}", icaoCode);
                return Collections.emptyList();
            }
            log.info("Received {} / {} NOTAM(s) for {}",
                    response.getItems().size(), response.getTotalCount(), icaoCode);
            return response.getItems();

        } catch (HttpClientErrorException.NotFound e) {
            log.warn("No NOTAMs found for ICAO code: {}", icaoCode);
            return Collections.emptyList();
        } catch (RestClientException e) {
            log.error("FAA API request failed for {}: {}", icaoCode, e.getMessage());
            throw new RuntimeException("Failed to reach FAA NOTAM API: " + e.getMessage(), e);
        }
    }
}
