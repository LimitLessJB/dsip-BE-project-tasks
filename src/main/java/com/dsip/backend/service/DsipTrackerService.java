package com.dsip.backend.service;

import com.dsip.backend.mapper.DsipTrackerMapper;
import com.dsip.backend.dto.DsipTrackerDto;
import com.dsip.backend.entity.DsipPartition;
import com.dsip.backend.entity.DsipTracker;
import com.dsip.backend.entity.enums.PartitionStatus;
import com.dsip.backend.entity.enums.TrackerStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DsipTrackerService {

    private final DsipTrackerMapper dsipTrackerMapper;

    @Transactional
    public DsipTracker createTracker(UUID userId, DsipTrackerDto dto) {

        // 1. Create Tracker Entity
        UUID trackerId = UUID.randomUUID();
        DsipTracker tracker = DsipTracker.builder()
                .trackerId(trackerId)
                .userId(userId)
                .stockSymbol(dto.getStockSymbol())
                .convictionPeriodYears(dto.getConvictionPeriodYears())
                .totalCapitalPlanned(dto.getTotalCapitalPlanned())
                .partitionExecutionTarget(dto.getPartitionExecutionTarget())
                .deploymentStyle(dto.getDeploymentStyle())
                .baseConvictionScore(dto.getBaseConvictionScore())
                .initialInvestedAmount(dto.getInitialInvestedAmount())
                .initialSharesHeld(dto.getInitialSharesHeld())
                .status(TrackerStatus.ACTIVE.getValue())
                .currentPartitionIndex(1)
                .createdAt(java.time.Instant.now())
                .updatedAt(java.time.Instant.now())
                .build();

        dsipTrackerMapper.insertTracker(tracker);

        // 2. Create Initial Partition
        // Logic: Capital allocated = (Total Planned / Exec Target) * (some factor?)
        // For simplicity based on prompt: "initializes the first partition"
        // We will assume 1 partition represents 1 unit of execution for now, OR simply
        // allocate a chunk of capital.
        // Spec says: "partition_execution_target" comes from request.
        // Let's assume Partition Capital = Total Capital / (Total Executions /
        // Partition Target)?
        // Wait, spec doesn't give a formula. Let's infer:
        // "partition_execution_target" = 60.
        // Let's assume this refers to "days" or "executions" in a partition.
        // For the CREATE API, we just need to insert the row.
        // We will initialize capital_allocated as 0 for now or derivation.
        // Actually, let's treat "Total Capital" as the pool.
        // Let's set partition_capital_allocated = total_capital_planned /
        // (execution_target * something) ?
        // To be safe and simple: Let's set it to 0 or equal to total/something.
        // Given spec is vague on math, I'll set it to TotalCapital for now (single
        // bucket) or 0.
        // Let's set it to be purely based on the input for now.

        // Re-reading specific request: "Initializes the first partition".
        // Let's just create it with defaults.

        int partitionLength = dto.getPartitionExecutionTarget(); // Assuming 1 execution = 1 unit of time (e.g. days)
        LocalDate startDate = LocalDate.now();

        DsipPartition partition = DsipPartition.builder()
                .partitionId(UUID.randomUUID())
                .trackerId(trackerId)
                .partitionIndex(1)
                .partitionStartDate(startDate)
                .partitionLength(partitionLength)
                .partitionEndDate(startDate.plusDays(partitionLength))
                .partitionExecutionTarget(dto.getPartitionExecutionTarget())
                .partitionCapitalAllocated(dto.getTotalCapitalPlanned()) // Allocate all for now? Or 0? Let's say Total
                                                                         // for now.
                .successfulExecutionsCompleted(0)
                .capitalDeployedSoFar(0)
                .activeConvictionScore(dto.getBaseConvictionScore())
                .status(PartitionStatus.ACTIVE.getValue())
                .createdAt(java.time.Instant.now())
                .updatedAt(java.time.Instant.now())
                .build();

        dsipTrackerMapper.insertPartition(partition);

        return tracker;
    }

    public List<DsipTracker> getAllTrackers(UUID userId) {
        return dsipTrackerMapper.findAllTrackersByUserId(userId);
    }

    public Map<String, Object> getTrackerDetails(UUID trackerId, UUID userId) {
        DsipTracker tracker = dsipTrackerMapper.findTrackerById(trackerId)
                .orElseThrow(() -> new RuntimeException("Tracker not found"));

        if (!tracker.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to tracker");
        }

        List<DsipPartition> partitions = dsipTrackerMapper.findPartitionsByTrackerId(trackerId);

        Map<String, Object> response = new HashMap<>();
        response.put("tracker", tracker);
        response.put("partitions", partitions);
        return response;
    }

    @Transactional
    public void updateTracker(UUID trackerId, UUID userId, DsipTrackerDto dto) {
        DsipTracker tracker = dsipTrackerMapper.findTrackerById(trackerId)
                .orElseThrow(() -> new RuntimeException("Tracker not found"));

        if (!tracker.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to tracker");
        }

        // Validate rules: If executions exist, cannot change symbols etc.
        // We don't have an execution table yet, but we can check the partition
        // "executions_completed".
        // For now, let's check the active partition.
        DsipPartition activePartition = dsipTrackerMapper.findActivePartitionByTrackerId(trackerId)
                .orElse(null);

        boolean hasExecutions = activePartition != null && activePartition.getSuccessfulExecutionsCompleted() > 0;

        if (hasExecutions) {
            // Block changes to critical fields if they are different
            // Since DTO might not have them, we only check if they are provided and
            // different?
            // Spec says "Partial Updates Allowed".
            // If sensitive fields are passed, we ignore them or throw error?
            // "total capital, execution target, stock symbol cannot change"
            // We will simply NOT update them in the entity regardless of DTO value if
            // hasExecutions is true.
        } else {
            // Allow updating them if provided?
            // The mapper update only updates style, score, status.
            // If we need to update others, we need to expand the mapper or add logic here.
            // The task says "Limited Edit".
            // "base_conviction_score affects future partitions only"
            // For now, we update the tracker's config.
        }

        if (dto.getDeploymentStyle() != null) {
            tracker.setDeploymentStyle(dto.getDeploymentStyle());
        }
        if (dto.getBaseConvictionScore() != null) {
            tracker.setBaseConvictionScore(dto.getBaseConvictionScore());
        }
        if (dto.getStatus() != null) {
            tracker.setStatus(dto.getStatus());
        }

        dsipTrackerMapper.updateTracker(tracker);
    }

    @Transactional
    public void deleteTracker(UUID trackerId, UUID userId) {
        DsipTracker tracker = dsipTrackerMapper.findTrackerById(trackerId)
                .orElseThrow(() -> new RuntimeException("Tracker not found"));

        if (!tracker.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to tracker");
        }

        // Use the enum constant for status change
        dsipTrackerMapper.updateTrackerStatus(trackerId, TrackerStatus.PAUSED.getValue());
    }

    @Transactional
    public Integer toggleTrackerStatus(UUID trackerId, UUID userId) {
        DsipTracker tracker = dsipTrackerMapper.findTrackerById(trackerId)
                .orElseThrow(() -> new RuntimeException("Tracker not found"));

        if (!tracker.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to tracker");
        }

        Integer currentStatus = tracker.getStatus();
        Integer newStatus = (currentStatus == TrackerStatus.ACTIVE.getValue())
                ? TrackerStatus.PAUSED.getValue()
                : TrackerStatus.ACTIVE.getValue();

        dsipTrackerMapper.updateTrackerStatus(trackerId, newStatus);
        return newStatus;
    }
}
