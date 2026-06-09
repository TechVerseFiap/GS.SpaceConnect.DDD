package com.spacemining.application.usecase;

import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnvironmentalConditionUseCaseTest {
    @Test
    void registersConditionOnlyForExistingMission() {
        var conditions = new InMemoryRepositories.Conditions();
        var missions = new InMemoryRepositories.Missions();
        var useCase = new EnvironmentalConditionUseCase(conditions, missions);
        Mission mission = missions.save(new Mission(
                "Lunar", "body-1", LocalDate.now(), "Survey"));

        var condition = useCase.register(
                mission.getMissionId(), 10, 20, 0, -100, 0, 15, 2);

        assertEquals(15, condition.getRadiationLevelMsv());
        assertThrows(EntityNotFoundException.class, () ->
                useCase.register("missing", 10, 20, 0, -100, 0, 15, 2));
    }
}
