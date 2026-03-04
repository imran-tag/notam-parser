package com.example.notamparser.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Top-level response envelope from the FAA NOTAM Search API.
 * <p>
 * Endpoint: GET https://api.faa.gov/notamSearch/api/notams
 * Docs:     https://api.faa.gov/notamSearch/swagger-ui/index.html
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FaaNotamResponse {

    /** Total number of NOTAMs matching the query (may exceed pageSize). */
    @JsonProperty("totalCount")
    private int totalCount;

    /** Page size used for this request. */
    @JsonProperty("pageSize")
    private int pageSize;

    /** The actual list of NOTAM items on this page. */
    @JsonProperty("items")
    private List<FaaNotamItem> items;
}
