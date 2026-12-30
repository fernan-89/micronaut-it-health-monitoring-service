package com.thinklab.infrastructure.adapter.out.persistence.repository;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.reactivestreams.client.MongoCollection;
import com.thinklab.domain.model.ProbeResult;
import com.thinklab.domain.repository.ProbeResultRepository;
import com.thinklab.kit.data.ServiceDatabase;
import jakarta.inject.Singleton;
import org.bson.Document;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.UUID;

/** The expiring history of probe results: one small document per probe (a TTL index on {@code at} removes it), read newest first. */
@Singleton
public class ProbeResultMongoRepositoryAdapter implements ProbeResultRepository {

    static final String COLLECTION_NAME = "probe_results";

    private final ServiceDatabase database;

    public ProbeResultMongoRepositoryAdapter(ServiceDatabase database) {
        this.database = database;
    }

    private MongoCollection<Document> getCollection() {
        return database.collection(COLLECTION_NAME);
    }

    @Override
    public Mono<Void> add(UUID checkId, UUID organisationId, ProbeResult result) {
        Document entry = new Document("checkId", checkId).append("organisationId", organisationId).append("at", Date.from(result.at()))
                .append("ok", result.ok()).append("statusCode", result.statusCode()).append("latencyMillis", result.latencyMillis()).append("error", result.error());
        return Mono.from(getCollection().insertOne(entry)).then();
    }

    @Override
    public Flux<ProbeResult> findRecent(UUID checkId, UUID organisationId, int limit) {
        return Flux.from(getCollection().find(Filters.and(Filters.eq("checkId", checkId), Filters.eq("organisationId", organisationId)))
                        .sort(Sorts.descending("at")).limit(limit))
                .map(doc -> new ProbeResult(doc.getDate("at").toInstant(), doc.getBoolean("ok"), doc.getInteger("statusCode"), doc.getLong("latencyMillis"), doc.getString("error")));
    }
}
