package com.spacemining.application.usecase;

import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.valueobject.CelestialBodyType;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CelestialBodyUseCaseTest {
    @Test
    void updatesBodyAndPreventsDeletionWhenMissionUsesIt() {
        var bodies = new InMemoryRepositories.CelestialBodies();
        var missions = new InMemoryRepositories.Missions();
        var useCase = new CelestialBodyUseCase(bodies, missions);
        var body = useCase.create("Moon", CelestialBodyType.MOON, "Satellite");

        useCase.update(body.getId(), "Luna", CelestialBodyType.MOON, "Earth satellite");
        missions.save(new com.spacemining.domain.entity.Mission(
                "Lunar mission", body.getId(), LocalDate.now(), "Survey"));

        assertEquals("Luna", body.getName());
        assertThrows(BusinessRuleException.class, () -> useCase.delete(body.getId()));
    }
}
