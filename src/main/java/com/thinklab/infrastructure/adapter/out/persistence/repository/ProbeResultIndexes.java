package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.IndexModel;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.thinklab.kit.data.DeclaredIndexes;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * The indexes of the collection, which the kit creates at startup (kit ADR-012). The results of one check, newest first, and a result is
 * forgotten after seven days.
 */
@Singleton
public class ProbeResultIndexes implements DeclaredIndexes {

    @Override
    public String collection() {
        return ProbeResultMongoRepositoryAdapter.COLLECTION_NAME;
    }

    @Override
    public List<IndexModel> indexes() {
        return List.of(
                new IndexModel(Indexes.compoundIndex(Indexes.ascending("checkId"), Indexes.descending("at")),
                        new IndexOptions().name("checkId_1_at_-1")),
                new IndexModel(Indexes.ascending("at"), new IndexOptions().name("at_ttl").expireAfter(7L, TimeUnit.DAYS)));
    }
}
