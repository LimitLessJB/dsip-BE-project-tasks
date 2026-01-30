package com.dsip.backend.controller;

import com.dsip.backend.auth.CurrentUser;
import com.dsip.backend.dto.DsipTrackerDto;
import com.dsip.backend.entity.DsipTracker;
import com.dsip.backend.entity.User;
import com.dsip.backend.service.DsipTrackerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/dsip-trackers")
@RequiredArgsConstructor
@Slf4j
public class DsipTrackerController {

    private final DsipTrackerService dsipTrackerService;

    @PostMapping
    public ResponseEntity<DsipTrackerDto> createTracker(
            @CurrentUser User user,
            @Valid @RequestBody DsipTrackerDto request) {

        DsipTracker tracker = dsipTrackerService.createTracker(user.getId(), request);

        return ResponseEntity.ok(DsipTrackerDto.fromEntity(tracker));
    }

    @GetMapping
    public ResponseEntity<List<DsipTrackerDto>> getAllTrackers(
            @CurrentUser User user) {

        List<DsipTracker> trackers = dsipTrackerService.getAllTrackers(user.getId());
        List<DsipTrackerDto> dtos = trackers.stream()
                .map(DsipTrackerDto::fromEntity)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{trackerId}")
    public ResponseEntity<Map<String, Object>> getTrackerDetails(
            @CurrentUser User user,
            @PathVariable UUID trackerId) {

        Map<String, Object> details = dsipTrackerService.getTrackerDetails(trackerId, user.getId());

        // Convert the tracker entity to a DTO for a consistent API response
        if (details.containsKey("tracker") && details.get("tracker") instanceof DsipTracker tracker) {
            details.put("tracker", DsipTrackerDto.fromEntity(tracker));
        }

        return ResponseEntity.ok(details);
    }

    @PutMapping("/{trackerId}")
    public ResponseEntity<Map<String, String>> updateTracker(
            @CurrentUser User user,
            @PathVariable UUID trackerId,
            @Valid @RequestBody DsipTrackerDto request) {

        dsipTrackerService.updateTracker(trackerId, user.getId(), request);
        return ResponseEntity.ok(Map.of("status", "UPDATED"));
    }

    @PatchMapping("/{trackerId}/toggleStatus")
    public ResponseEntity<Map<String, Object>> toggleStatus(
            @CurrentUser User user,
            @PathVariable UUID trackerId) {

        Integer newStatus = dsipTrackerService.toggleTrackerStatus(trackerId, user.getId());
        return ResponseEntity.ok(Map.of(
                "status", "UPDATED",
                "new_status", newStatus));
    }
}
