package com.dearlavion.storeengine.masterdata.destination;

import com.dearlavion.storeengine.masterdata.destination.model.Destination;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/destinations")
public class DestinationController extends AbstractReferenceItemController<Destination> {
    public DestinationController(DestinationService service) {
        super(service);
    }
}
