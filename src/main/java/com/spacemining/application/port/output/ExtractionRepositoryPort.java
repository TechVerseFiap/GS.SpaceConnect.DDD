package com.spacemining.application.port.output;

import com.spacemining.domain.entity.Extraction;
import java.util.List;
import java.util.Optional;

public interface ExtractionRepositoryPort {
    Extraction save(Extraction extraction);
    Optional<Extraction> findById(String extractionId);
    List<Extraction> findAll();
    List<Extraction> findByMissionId(String missionId);
    List<Extraction> findByRobotId(String robotId);
    void deleteById(String extractionId);
}
