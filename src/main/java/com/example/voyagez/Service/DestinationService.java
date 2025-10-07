package com.example.voyagez.Service;

import com.example.voyagez.Repository.DestinationRepository;
import com.example.voyagez.Entity.Destination; // Import correct de VOTRE classe Destination
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DestinationService {

    @Autowired
    private DestinationRepository destinationRepository;

    public List<Destination> getAllDestinations() {
        return destinationRepository.findAll();
    }

    public Destination getDestinationById(Long id) {
        Optional<Destination> destination = destinationRepository.findById(id);
        return destination.orElseThrow(() ->
                new RuntimeException("Destination non trouvée avec l'ID: " + id));
    }

    public List<Destination> filterDestinations(String region, String budget,
                                                Double minRating, Boolean available) {
        return destinationRepository.findByFilters(region, budget, minRating, available);
    }

    public List<Destination> searchDestinations(String searchTerm) {
        return destinationRepository.search(searchTerm);
    }

    public Destination createDestination(Destination destination) {
        return destinationRepository.save(destination);
    }

    public Destination updateDestination(Long id, Destination destinationDetails) {
        Destination destination = getDestinationById(id);

        destination.setTitle(destinationDetails.getTitle());
        destination.setLocation(destinationDetails.getLocation());
        destination.setDescription(destinationDetails.getDescription());
        destination.setFeatures(destinationDetails.getFeatures());
        destination.setPrice(destinationDetails.getPrice());
        destination.setRating(destinationDetails.getRating());
        destination.setImages(destinationDetails.getImages());
        destination.setRegion(destinationDetails.getRegion());
        destination.setBudget(destinationDetails.getBudget());
        destination.setDuration(destinationDetails.getDuration());
        destination.setAvailable(destinationDetails.getAvailable());
        destination.setMaxTravelers(destinationDetails.getMaxTravelers());

        return destinationRepository.save(destination);
    }

    public void deleteDestination(Long id) {
        Destination destination = getDestinationById(id);
        destinationRepository.delete(destination);
    }

    public List<Destination> getAvailableDestinations() {
        return destinationRepository.findByAvailableTrue();
    }

    public List<Destination> getDestinationsByRegion(String region) {
        return destinationRepository.findByRegion(region);
    }

    public List<Destination> getDestinationsByBudget(String budget) {
        return destinationRepository.findByBudget(budget);
    }

    public List<Destination> getDestinationsByMinRating(Double minRating) {
        return destinationRepository.findByRatingGreaterThanEqual(minRating);
    }

    // Méthodes supplémentaires utiles
    public List<Destination> getDestinationsByRegionAndBudget(String region, String budget) {
        return destinationRepository.findByRegionAndBudget(region, budget);
    }

    public List<Destination> getFeaturedDestinations() {
        return destinationRepository.findByRatingGreaterThanEqualAndAvailableTrue(4.5);
    }

    public long countDestinations() {
        return destinationRepository.count();
    }

    public boolean existsById(Long id) {
        return destinationRepository.existsById(id);
    }
}