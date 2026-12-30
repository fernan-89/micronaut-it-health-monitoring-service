package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.IndexModel;
import com.thinklab.kit.data.DeclaredIndexes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Which indexes the service asks the kit for. That MongoDB creates and obeys them is proved in the integration suite. */
class DeclaredIndexesTest {

    private static List<String> names(DeclaredIndexes declared, Predicate<IndexModel> which) {
        return declared.indexes().stream().filter(which).map(index -> index.getOptions().getName()).toList();
    }

    @Test
    @DisplayName("health check: every index keeps the name it has in the databases that already exist")
    void healthCheckIndexes() {
        HealthCheckIndexes declared = new HealthCheckIndexes();

        assertEquals(HealthCheckMongoRepositoryAdapter.COLLECTION_NAME, declared.collection());
        assertEquals(List.of("organisationId_1_name_1", "status_1_nextDueAt_1", "organisationId_1_health_1", "organisationId_1_assetId_1"), names(declared, index -> true));
        assertEquals(List.of("organisationId_1_name_1"), names(declared, index -> index.getOptions().isUnique()));
    }

    @Test
    @DisplayName("probe result: every index keeps the name it has in the databases that already exist")
    void probeResultIndexes() {
        ProbeResultIndexes declared = new ProbeResultIndexes();

        assertEquals(ProbeResultMongoRepositoryAdapter.COLLECTION_NAME, declared.collection());
        assertEquals(List.of("checkId_1_at_-1", "at_ttl"), names(declared, index -> true));
        assertEquals(List.of(), names(declared, index -> index.getOptions().isUnique()));
        assertEquals(List.of("at_ttl"), names(declared, index -> Long.valueOf(604800L).equals(index.getOptions().getExpireAfter(TimeUnit.SECONDS))));
    }
}
