package com.dearlavion.storeengine.masterdata.party;

import com.dearlavion.storeengine.masterdata.party.model.Party;
import com.dearlavion.storeengine.masterdata.common.AbstractReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/parties")
public class PartyController extends AbstractReferenceItemController<Party> {
    public PartyController(PartyService service) {
        super(service);
    }
}
