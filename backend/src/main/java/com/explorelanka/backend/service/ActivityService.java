package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.ActivityDTO;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
@Service
public class ActivityService extends CrudService<Activity, ActivityDTO> {

    public ActivityService(ActivityRepository repository) {
        super(repository);
    }
    protected Activity newEntity() {
        return new Activity();
    }
    protected void apply(Activity e, ActivityDTO d) {
        e.setName(d.name());
        e.setDescription(d.description());
        e.setPrice(d.price());
        e.setDuration(d.duration());

    }
}
