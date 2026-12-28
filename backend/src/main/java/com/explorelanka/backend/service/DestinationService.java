package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.DestinationDTO;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
@Service
public class DestinationService extends CrudService<Destination, DestinationDTO> {

    public DestinationService(DestinationRepository repository) {
        super(repository);
    }
    protected Destination newEntity() {
        return new Destination();
    }
    protected void apply(Destination e, DestinationDTO d) {
        e.setName(d.name());
        e.setLocation(d.location());
        e.setDescription(d.description());
        e.setImageUrl(d.imageUrl());
        e.setCategory(d.category());
        e.setAvailability(d.availability());

    }
}
