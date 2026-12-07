package com.dearlavion.storeengine.masterdata.transportation;

import com.dearlavion.storeengine.masterdata.transportation.model.TransportationMode;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import org.springframework.stereotype.Service;

@Service
public class TransportationModeService extends AbstractReferenceItemService<TransportationMode> {
    public TransportationModeService(TransportationModeRepository repository) {
        super(repository, TransportationMode::new, "TransportationMode");
    }
}
