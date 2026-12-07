package com.dearlavion.storeengine.masterdata.activity;

import com.dearlavion.storeengine.masterdata.activity.model.Activity;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/activities")
public class ActivityController extends AbstractReferenceItemController<Activity> {
    public ActivityController(ActivityService service) {
        super(service);
    }
}
