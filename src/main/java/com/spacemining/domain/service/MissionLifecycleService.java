package com.spacemining.domain.service;

import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.exception.BusinessRuleException;

/**
 * DOMAIN SERVICE – MissionLifecycleService
 * Gerencia transições de status da missão com validações de negócio.
 * Demonstra: Abstração, Encapsulamento de regras complexas
 */
public class MissionLifecycleService {

    public void startMission(Mission mission, int assignedRobotsCount) {
        if (assignedRobotsCount == 0) {
            throw new BusinessRuleException(
                "Mission [%s] cannot be started without at least one assigned robot".formatted(mission.getName()));
        }
        mission.start();
    }

    public void completeMission(Mission mission, long openCriticalAlerts) {
        if (openCriticalAlerts > 0) {
            throw new BusinessRuleException(
                "Mission [%s] has %d unresolved CRITICAL alert(s). Resolve them first."
                    .formatted(mission.getName(), openCriticalAlerts));
        }
        mission.complete();
    }

    public void cancelMission(Mission mission) {
        mission.cancel();
    }
}
