package com.dearlavion.storeengine.masterdata.party;

import com.dearlavion.storeengine.masterdata.party.model.Party;
import com.dearlavion.storeengine.masterdata.common.AbstractAdminReferenceItemController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/parties")
public class AdminPartyController extends AbstractAdminReferenceItemController<Party> {
    public AdminPartyController(PartyService service) {
        super(service);
    }
}
