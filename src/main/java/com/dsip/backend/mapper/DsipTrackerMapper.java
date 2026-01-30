package com.dsip.backend.mapper;

import com.dsip.backend.entity.DsipPartition;
import com.dsip.backend.entity.DsipTracker;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface DsipTrackerMapper {

    // Tracker Operations
    int insertTracker(DsipTracker tracker);

    Optional<DsipTracker> findTrackerById(@Param("trackerId") UUID trackerId);

    List<DsipTracker> findAllTrackersByUserId(@Param("userId") UUID userId);

    int updateTracker(DsipTracker tracker);

    // Soft delete (change status to PAUSED/DELETED)
    int updateTrackerStatus(@Param("trackerId") UUID trackerId, @Param("status") int status);

    // Partition Operations
    int insertPartition(DsipPartition partition);

    List<DsipPartition> findPartitionsByTrackerId(@Param("trackerId") UUID trackerId);

    Optional<DsipPartition> findActivePartitionByTrackerId(@Param("trackerId") UUID trackerId);
}
