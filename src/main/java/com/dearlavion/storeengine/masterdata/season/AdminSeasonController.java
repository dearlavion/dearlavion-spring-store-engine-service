package com.dearlavion.storeengine.masterdata.season;

import com.dearlavion.storeengine.masterdata.season.model.Season;
import com.dearlavion.storeengine.masterdata.common.AbstractAdminReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/seasons")
public class AdminSeasonController extends AbstractAdminReferenceItemController<Season> {
    public AdminSeasonController(SeasonService service) {
        super(service);
    }
}
