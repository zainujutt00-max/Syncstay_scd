package com.mycompany.pbl.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mycompany.pbl.model.OsmPlace;
import com.mycompany.pbl.service.OsmLocationService;

@RestController
@RequestMapping("/api/location")
public class LocationController {

    private final OsmLocationService osmLocationService;

    public LocationController(OsmLocationService osmLocationService) {
        this.osmLocationService = osmLocationService;
    }

    @GetMapping("/search")
    public List<OsmPlace> search(@RequestParam("q") String query) {
        return osmLocationService.search(query);
    }

    @GetMapping("/reverse")
    public OsmPlace reverse(@RequestParam double lat, @RequestParam double lon) {
        return osmLocationService.reverse(lat, lon).orElse(null);
    }
}
