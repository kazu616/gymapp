package vn.gymapp.backend.controller;

import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.response.common.HealthResponse;
import vn.gymapp.backend.model.enums.HealthStatus;

@RestController
@RequestMapping("/api")
public class HealthController {
    private final ApplicationAvailability availability;

    public HealthController(ApplicationAvailability availability) {
        this.availability = availability;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> health() {
        boolean ready=availability.getReadinessState()==ReadinessState.ACCEPTING_TRAFFIC;
        return ResponseEntity.status(ready?200:503).body(new HealthResponse(ready?HealthStatus.UP.name():HealthStatus.STARTING.name()));
    }
}
