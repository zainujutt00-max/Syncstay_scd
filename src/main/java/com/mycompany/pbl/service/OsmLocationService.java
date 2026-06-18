package com.mycompany.pbl.service;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.mycompany.pbl.model.OsmPlace;

@Service
public class OsmLocationService {

    private static final String NOMINATIM_SEARCH = "https://nominatim.openstreetmap.org/search";
    private static final String NOMINATIM_REVERSE = "https://nominatim.openstreetmap.org/reverse";
    private final RestTemplate restTemplate = new RestTemplate();

    public List<OsmPlace> search(String query) {
        if (query == null || query.trim().length() < 3) {
            return List.of();
        }
        URI uri = UriComponentsBuilder.fromHttpUrl(NOMINATIM_SEARCH)
                .queryParam("q", query.trim())
                .queryParam("format", "json")
                .queryParam("limit", 5)
                .queryParam("accept-language", "en")
                .build()
                .encode()
                .toUri();

        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                    uri, HttpMethod.GET, englishHeaders(),
                    new org.springframework.core.ParameterizedTypeReference<>() {});
            List<OsmPlace> results = new ArrayList<>();
            if (response.getBody() == null) {
                return results;
            }
            for (Map<String, Object> row : response.getBody()) {
                String name = String.valueOf(row.getOrDefault("display_name", ""));
                double lat = parseDouble(row.get("lat"));
                double lon = parseDouble(row.get("lon"));
                if (!name.isBlank()) {
                    results.add(new OsmPlace(name, lat, lon));
                }
            }
            return results;
        } catch (Exception e) {
            return List.of();
        }
    }

    public Optional<OsmPlace> reverse(double lat, double lon) {
        URI uri = UriComponentsBuilder.fromHttpUrl(NOMINATIM_REVERSE)
                .queryParam("lat", lat)
                .queryParam("lon", lon)
                .queryParam("format", "json")
                .queryParam("accept-language", "en")
                .build()
                .encode()
                .toUri();

        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    uri, HttpMethod.GET, englishHeaders(),
                    new org.springframework.core.ParameterizedTypeReference<>() {});
            Map<String, Object> body = response.getBody();
            if (body == null) {
                return Optional.empty();
            }
            String name = String.valueOf(body.getOrDefault("display_name", ""));
            if (name.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(new OsmPlace(name, lat, lon));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private HttpEntity<Void> englishHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "SyncStay/1.0 (SCD Java Project)");
        headers.set("Accept-Language", "en");
        return new HttpEntity<>(headers);
    }

    private double parseDouble(Object value) {
        if (value == null) {
            return 0;
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
