package com.dearlavion.storeengine.masterdata.season;

import com.dearlavion.storeengine.masterdata.season.model.Season;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/seasons")
public class SeasonController extends AbstractReferenceItemController<Season> {
    public SeasonController(SeasonService service) {
        super(service);
    }
}
