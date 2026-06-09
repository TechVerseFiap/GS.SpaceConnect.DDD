package com.spacemining.application.port.output;

import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.valueobject.MissionStatus;

import java.util.List;
import java.util.Optional;

public interface MissionRepositoryPort {
    Mission save(Mission mission);
    Optional<Mission> findById(String missionId);
    List<Mission> findAll();
    List<Mission> findByStatus(MissionStatus status);
    List<Mission> findByCelestialBodyId(String celestialBodyId);
    void deleteById(String missionId);
}
