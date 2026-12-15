package com.eventflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="order_snapshots", uniqueConstraints = @UniqueConstraint(
        name="uq_snapshot_aggregate_version", columnNames={"aggregate_id","aggregate_version"}))
public class OrderSnapshot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="aggregate_id", nullable=false) private UUID aggregateId;
    @Column(name="aggregate_version", nullable=false) private Long aggregateVersion;
    @Column(name="snapshot_data", nullable=false, columnDefinition="text") private String snapshotData;
    @Column(name="created_at", nullable=false) private Instant createdAt;
    protected OrderSnapshot() { }
    public OrderSnapshot(UUID aggregateId, Long aggregateVersion, String snapshotData, Instant createdAt) {
        this.aggregateId=aggregateId; this.aggregateVersion=aggregateVersion;
        this.snapshotData=snapshotData; this.createdAt=createdAt;
    }
    public Long getAggregateVersion(){return aggregateVersion;}
    public String getSnapshotData(){return snapshotData;}
    public Instant getCreatedAt(){return createdAt;}
}
