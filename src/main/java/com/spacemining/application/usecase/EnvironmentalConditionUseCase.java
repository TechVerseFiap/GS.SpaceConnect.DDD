package com.spacemining.application.usecase;

import com.spacemining.application.port.input.EnvironmentalConditionOperations;
import com.spacemining.application.port.output.EnvironmentalConditionRepositoryPort;
import com.spacemining.application.port.output.MissionRepositoryPort;
import com.spacemining.domain.entity.EnvironmentalCondition;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.valueobject.Coordinate;

import java.util.List;

public class EnvironmentalConditionUseCase implements EnvironmentalConditionOperations {
    private final EnvironmentalConditionRepositoryPort repository;
    private final MissionRepositoryPort missionRepository;

    public EnvironmentalConditionUseCase(EnvironmentalConditionRepositoryPort repository,
                                         MissionRepositoryPort missionRepository) {
        this.repository = repository;
        this.missionRepository = missionRepository;
    }

    @Override
    public EnvironmentalCondition register(
            String missionId, double latitude, double longitude, double altitude,
            double temperature, double pressure, double radiation, double windSpeed) {
        missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission", missionId));
        EnvironmentalCondition condition = new EnvironmentalCondition(
                missionId, new Coordinate(latitude, longitude, altitude),
                temperature, pressure, radiation, windSpeed);
        return repository.save(condition);
    }

    @Override
    public EnvironmentalCondition findById(String conditionId) {
        return repository.findById(conditionId)
                .orElseThrow(() -> new EntityNotFoundException("EnvironmentalCondition", conditionId));
    }

    @Override
    public List<EnvironmentalCondition> findAll() {
        return repository.findAll();
    }

    @Override
    public List<EnvironmentalCondition> findByMissionId(String missionId) {
        return repository.findByMissionId(missionId);
    }

    @Override
    public EnvironmentalCondition correct(
            String conditionId, double latitude, double longitude, double altitude,
            double temperature, double pressure, double radiation, double windSpeed) {
        EnvironmentalCondition current = findById(conditionId);
        EnvironmentalCondition corrected = new EnvironmentalCondition(
                current.getConditionId(),
                current.getMissionId(),
                new Coordinate(latitude, longitude, altitude),
                temperature,
                pressure,
                radiation,
                windSpeed,
                current.getRecordedAt());
        return repository.save(corrected);
    }

    @Override
    public void delete(String conditionId) {
        findById(conditionId);
        repository.deleteById(conditionId);
    }
}
