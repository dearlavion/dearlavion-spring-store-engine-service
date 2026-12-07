package com.dearlavion.storeengine.masterdata.transportation;

import com.dearlavion.storeengine.masterdata.transportation.model.TransportationMode;
import com.dearlavion.storeengine.masterdata.common.AbstractAdminReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/transportation-modes")
public class AdminTransportationModeController extends AbstractAdminReferenceItemController<TransportationMode> {
    public AdminTransportationModeController(TransportationModeService service) {
        super(service);
    }
}
