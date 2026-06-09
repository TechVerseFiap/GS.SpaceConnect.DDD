package com.spacemining.application.port.output;

import com.spacemining.domain.entity.EnvironmentalCondition;

import java.util.List;
import java.util.Optional;

public interface EnvironmentalConditionRepositoryPort {
    EnvironmentalCondition save(EnvironmentalCondition condition);
    Optional<EnvironmentalCondition> findById(String conditionId);
    List<EnvironmentalCondition> findAll();
    List<EnvironmentalCondition> findByMissionId(String missionId);
    void deleteById(String conditionId);
}
