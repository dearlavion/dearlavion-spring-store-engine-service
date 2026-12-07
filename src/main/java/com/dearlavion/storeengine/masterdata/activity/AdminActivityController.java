package com.dearlavion.storeengine.masterdata.activity;

import com.dearlavion.storeengine.masterdata.activity.model.Activity;
import com.dearlavion.storeengine.masterdata.common.AbstractAdminReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/activities")
public class AdminActivityController extends AbstractAdminReferenceItemController<Activity> {
    public AdminActivityController(ActivityService service) {
        super(service);
    }
}
