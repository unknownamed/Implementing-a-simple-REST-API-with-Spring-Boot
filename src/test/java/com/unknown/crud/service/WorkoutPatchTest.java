package com.unknown.crud.service;

import com.unknown.crud.dto.WorkoutDto;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class WorkoutPatchTest {
    @Autowired WorkoutService workouts;
    @Autowired ObjectMapper json;

    @Test
    void distinguishesOmittedValuesFromExplicitNull() {
        var request = new WorkoutDto.CreateRequest();
        request.setWorkoutDate(LocalDate.of(2026, 10, 1));
        request.setWorkoutType("RUN");
        request.setDistanceKm(5.0);
        request.setDurationMinutes(30);
        var id = workouts.createWorkout(request).getId();
        try {
            var updated = workouts.updateWorkout(id, json.createObjectNode().put("durationMinutes", 28));
            assertEquals(28, updated.getDurationMinutes());
            assertEquals(5.0, updated.getDistanceKm());
            assertEquals(request.getWorkoutDate(), updated.getWorkoutDate());
            var invalid = json.createObjectNode().putNull("workoutDate").put("durationMinutes", 99);
            var error = assertThrows(ResponseStatusException.class, () -> workouts.updateWorkout(id, invalid));
            assertEquals(400, error.getStatusCode().value());
            assertEquals(28, workouts.getWorkout(id).getDurationMinutes());
            workouts.updateWorkout(id, json.createObjectNode().putNull("distanceKm"));
            assertNull(workouts.getWorkout(id).getDistanceKm());
        } finally {
            workouts.deleteWorkout(id);
        }
    }

    @Test
    void reportsMissingInputAndMissingRecord() {
        var incomplete = new WorkoutDto.CreateRequest();
        incomplete.setWorkoutType("RUN");
        var invalid = assertThrows(ResponseStatusException.class, () -> workouts.createWorkout(incomplete));
        assertEquals(400, invalid.getStatusCode().value());

        var missing = assertThrows(ResponseStatusException.class, () -> workouts.getWorkout(-1L));
        assertEquals(404, missing.getStatusCode().value());
    }
}
