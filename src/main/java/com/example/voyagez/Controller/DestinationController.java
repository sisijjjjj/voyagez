package com.example.voyagez.Controller;

import com.example.voyagez.Service.DestinationService;
import com.example.voyagez.Entity.Destination; // Import correct de VOTRE classe Destination
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/destinations")
@CrossOrigin(origins = "http://localhost:4200")
public class DestinationController {

    @Autowired
    private DestinationService destinationService;

    @GetMapping
    public ResponseEntity<List<Destination>> getAllDestinations() {
        return ResponseEntity.ok(destinationService.getAllDestinations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Destination> getDestination(@PathVariable Long id) {
        return ResponseEntity.ok(destinationService.getDestinationById(id));
    }

    @GetMapping("/filter")
    public ResponseEntity<List<Destination>> filterDestinations(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String budget,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Boolean available) {

        return ResponseEntity.ok(destinationService.filterDestinations(
                region, budget, minRating, available));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Destination>> searchDestinations(
            @RequestParam String searchTerm) {
        return ResponseEntity.ok(destinationService.searchDestinations(searchTerm));
    }

    @GetMapping("/region/{region}")
    public ResponseEntity<List<Destination>> getDestinationsByRegion(
            @PathVariable String region) {
        return ResponseEntity.ok(destinationService.getDestinationsByRegion(region));
    }

    @GetMapping("/budget/{budget}")
    public ResponseEntity<List<Destination>> getDestinationsByBudget(
            @PathVariable String budget) {
        return ResponseEntity.ok(destinationService.getDestinationsByBudget(budget));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Destination>> getAvailableDestinations() {
        return ResponseEntity.ok(destinationService.getAvailableDestinations());
    }

    @GetMapping("/featured")
    public ResponseEntity<List<Destination>> getFeaturedDestinations() {
        return ResponseEntity.ok(destinationService.getFeaturedDestinations());
    }

    @PostMapping
    public ResponseEntity<Destination> createDestination(@RequestBody Destination destination) {
        return ResponseEntity.ok(destinationService.createDestination(destination));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Destination> updateDestination(
            @PathVariable Long id, @RequestBody Destination destinationDetails) {
        return ResponseEntity.ok(destinationService.updateDestination(id, destinationDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDestination(@PathVariable Long id) {
        destinationService.deleteDestination(id);
        return ResponseEntity.noContent().build();
    }
}