package com.dearlavion.storeengine.masterdata.destination;

import com.dearlavion.storeengine.masterdata.destination.model.Destination;
import com.dearlavion.storeengine.masterdata.common.AbstractAdminReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/destinations")
public class AdminDestinationController extends AbstractAdminReferenceItemController<Destination> {
    public AdminDestinationController(DestinationService service) {
        super(service);
    }
}
