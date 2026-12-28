package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.OfferDTO;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
@Service
public class OfferService extends CrudService<Offer, OfferDTO> {
    private final PackageRepository packageRepository;
    private final UserRepository users;
    private final NotificationService notifications;
    public OfferService(OfferRepository repository, PackageRepository packageRepository, UserRepository users,
            NotificationService notifications) {
        super(repository);
        this.packageRepository = packageRepository;
        this.users = users;
        this.notifications = notifications;
    }
    @Override
    public Offer create(OfferDTO dto) {
        Offer offer = super.create(dto);
        users.findAll().stream().filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("TOURIST")))
                .forEach(u -> notifications.send(u,
                        "New offer: " + offer.getTitle() + " — " + offer.getDiscountPercentage() + "% off."));
        return offer;
    }
    protected Offer newEntity() {
        return new Offer();
    }
    protected void apply(Offer e, OfferDTO d) {
        e.setTitle(d.title());
        e.setDescription(d.description());
        e.setDiscountPercentage(d.discountPercentage());
        e.setStartDate(d.startDate());
        e.setEndDate(d.endDate());
        e.setTourPackage(packageRepository.findById(d.packageId())
                .orElseThrow(() -> new ResourceNotFoundException("TourPackage not found")));
        if (d.endDate().isBefore(d.startDate()))
            throw new IllegalArgumentException("End date cannot precede start date");
    }
}
