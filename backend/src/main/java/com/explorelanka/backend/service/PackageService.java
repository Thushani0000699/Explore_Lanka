package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.PackageDTO;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
@Service
public class PackageService extends CrudService<TourPackage, PackageDTO> {
    private final DestinationRepository destinationRepository;
    public PackageService(PackageRepository repository, DestinationRepository destinationRepository) {
        super(repository);
        this.destinationRepository = destinationRepository;
    }
    public java.util.List<TourPackage> search(String q, String category, java.math.BigDecimal maxPrice,
            Integer maxDuration) {
        String query = q == null ? "" : q.toLowerCase(java.util.Locale.ROOT);
        return findAll().stream().filter(
                p -> (p.getPackageName() + " " + p.getDestination().getName() + " " + p.getDestination().getLocation())
                        .toLowerCase(java.util.Locale.ROOT).contains(query))
                .filter(p -> category == null || category.isBlank()
                        || p.getDestination().getCategory().equalsIgnoreCase(category))
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .filter(p -> maxDuration == null || p.getDuration() <= maxDuration).toList();
    }
    protected TourPackage newEntity() {
        return new TourPackage();
    }
    protected void apply(TourPackage e, PackageDTO d) {
        e.setPackageName(d.packageName());
        e.setDestination(destinationRepository.findById(d.destinationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found")));
        e.setDuration(d.duration());
        e.setPrice(d.price());
        e.setDescription(d.description());
        e.setImageUrl(d.imageUrl());
        e.setAvailability(d.availability());

    }
}
