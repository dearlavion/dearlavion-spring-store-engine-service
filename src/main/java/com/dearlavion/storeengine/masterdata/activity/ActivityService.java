package com.dearlavion.storeengine.masterdata.activity;

import com.dearlavion.storeengine.masterdata.activity.model.Activity;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import org.springframework.stereotype.Service;

@Service
public class ActivityService extends AbstractReferenceItemService<Activity> {
    public ActivityService(ActivityRepository repository) {
        super(repository, Activity::new, "Activity");
    }
}
