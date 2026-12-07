package com.dearlavion.storeengine.masterdata.party;

import com.dearlavion.storeengine.masterdata.party.model.Party;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemService;
import org.springframework.stereotype.Service;

@Service
public class PartyService extends AbstractReferenceItemService<Party> {
    public PartyService(PartyRepository repository) {
        super(repository, Party::new, "Party");
    }
}
