package com.spacemining.application.port.input;

import com.spacemining.domain.entity.EnvironmentalCondition;

import java.util.List;

public interface EnvironmentalConditionOperations {
    EnvironmentalCondition register(String missionId, double latitude, double longitude, double altitude,
                                    double temperature, double pressure, double radiation, double windSpeed);
    EnvironmentalCondition findById(String conditionId);
    List<EnvironmentalCondition> findAll();
    List<EnvironmentalCondition> findByMissionId(String missionId);
    EnvironmentalCondition correct(String conditionId, double latitude, double longitude,
                                   double altitude, double temperature, double pressure,
                                   double radiation, double windSpeed);
    void delete(String conditionId);
}
