package com.dearlavion.storeengine.masterdata.transportation;

import com.dearlavion.storeengine.masterdata.transportation.model.TransportationMode;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transportation-modes")
public class TransportationModeController extends AbstractReferenceItemController<TransportationMode> {
    public TransportationModeController(TransportationModeService service) {
        super(service);
    }
}
