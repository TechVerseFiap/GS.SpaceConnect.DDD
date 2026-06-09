package com.spacemining.domain.service;

import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.exception.BusinessRuleException;

/**
 * DOMAIN SERVICE – ExtractionValidationService
 * Valida pré-condições para que uma extração seja registrada.
 */
public class ExtractionValidationService {
    public void validate(Mission mission, Robot robot) {
        if (!mission.isActive()) {
            throw new BusinessRuleException(
                "Extraction requires IN_PROGRESS mission. Current: " + mission.getStatus());
        }
        if (!robot.getStatus().isOperating()) {
            throw new BusinessRuleException(
                "Robot [%s] must be OPERATING. Current: %s"
                    .formatted(robot.getSerialNumber(), robot.getStatus()));
        }
    }
}
