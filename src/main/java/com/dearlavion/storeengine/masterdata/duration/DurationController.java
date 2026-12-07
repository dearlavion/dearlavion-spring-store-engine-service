package com.dearlavion.storeengine.masterdata.duration;

import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import com.dearlavion.storeengine.masterdata.duration.model.Duration;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/durations")
public class DurationController extends AbstractReferenceItemController<Duration> {
    public DurationController(DurationService service) {
        super(service);
    }
}
