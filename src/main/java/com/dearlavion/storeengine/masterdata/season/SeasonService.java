package com.dearlavion.storeengine.masterdata.season;

import com.dearlavion.storeengine.masterdata.season.model.Season;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import org.springframework.stereotype.Service;

@Service
public class SeasonService extends AbstractReferenceItemService<Season> {
    public SeasonService(SeasonRepository repository) {
        super(repository, Season::new, "Season");
    }
}
