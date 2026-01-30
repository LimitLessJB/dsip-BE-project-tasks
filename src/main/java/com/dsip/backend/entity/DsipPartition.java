package com.dsip.backend.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DsipPartition {
    private UUID partitionId;
    private UUID trackerId;

    private Integer partitionIndex;

    private LocalDate partitionStartDate;

    private Integer partitionExecutionTarget;
    private Integer partitionCapitalAllocated;

    private Integer successfulExecutionsCompleted;
    private Integer capitalDeployedSoFar;

    private Integer activeConvictionScore;

    private Integer status;

    private Integer partitionLength;
    private LocalDate partitionEndDate;

    private Instant createdAt;
    private Instant updatedAt;
}
