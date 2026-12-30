package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.thinklab.kit.data.DeclaredIndexes;
import jakarta.inject.Singleton;

import java.util.List;

/**
 * The indexes of the collection, which the kit creates at startup (kit ADR-012). The unique one is what refuses a repeated name when two
 * requests arrive together, and the others serve the checks that are due and the lists.
 */
@Singleton
public class HealthCheckIndexes implements DeclaredIndexes {

    @Override
    public String collection() {
        return HealthCheckMongoRepositoryAdapter.COLLECTION_NAME;
    }

    @Override
    public List<IndexModel> indexes() {
        return List.of(
                new IndexModel(Indexes.ascending("organisationId", "name"), new IndexOptions().name("organisationId_1_name_1").unique(true)),
                new IndexModel(Indexes.ascending("status", "nextDueAt"), new IndexOptions().name("status_1_nextDueAt_1")),
                new IndexModel(Indexes.ascending("organisationId", "health"), new IndexOptions().name("organisationId_1_health_1")),
                new IndexModel(Indexes.ascending("organisationId", "assetId"), new IndexOptions().name("organisationId_1_assetId_1")));
    }
}
