package com.dearlavion.storeengine.masterdata.collections;

import com.dearlavion.storeengine.masterdata.collections.model.CollectionDefinition;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CollectionDefinitionRepository extends MongoRepository<CollectionDefinition, String> {

    List<CollectionDefinition> findAllByOrderByLabelAsc();
}
