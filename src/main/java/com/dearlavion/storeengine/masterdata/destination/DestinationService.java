package com.dearlavion.storeengine.masterdata.destination;

import com.dearlavion.storeengine.masterdata.destination.model.Destination;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import org.springframework.stereotype.Service;

@Service
public class DestinationService extends AbstractReferenceItemService<Destination> {
    public DestinationService(DestinationRepository repository) {
        super(repository, Destination::new, "Destination");
    }
}
