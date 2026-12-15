package com.eventflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "event_store", uniqueConstraints = {
        @UniqueConstraint(name = "uq_event_aggregate_version", columnNames = {"aggregate_id", "aggregate_version"})
})
public class EventStoreEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="event_id", nullable=false, unique=true) private UUID eventId;
    @Column(name="aggregate_id", nullable=false) private UUID aggregateId;
    @Column(name="aggregate_type", nullable=false) private String aggregateType;
    @Column(name="event_type", nullable=false) private String eventType;
    @Column(name="event_version", nullable=false) private Integer eventVersion;
    @Column(name="aggregate_version", nullable=false) private Long aggregateVersion;
    @Column(name="event_data", nullable=false, columnDefinition="text") private String eventData;
    @Column(name="occurred_at", nullable=false) private Instant occurredAt;

    protected EventStoreEntry() { }
    public EventStoreEntry(UUID eventId, UUID aggregateId, String aggregateType, String eventType,
            Integer eventVersion, Long aggregateVersion, String eventData, Instant occurredAt) {
        this.eventId=eventId; this.aggregateId=aggregateId; this.aggregateType=aggregateType;
        this.eventType=eventType; this.eventVersion=eventVersion; this.aggregateVersion=aggregateVersion;
        this.eventData=eventData; this.occurredAt=occurredAt;
    }
    public UUID getEventId(){return eventId;}
    public UUID getAggregateId(){return aggregateId;}
    public String getEventType(){return eventType;}
    public Integer getEventVersion(){return eventVersion;}
    public Long getAggregateVersion(){return aggregateVersion;}
    public String getEventData(){return eventData;}
    public Instant getOccurredAt(){return occurredAt;}
}
