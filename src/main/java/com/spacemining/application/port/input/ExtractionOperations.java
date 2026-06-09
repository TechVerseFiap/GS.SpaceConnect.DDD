package com.spacemining.application.port.input;

import com.spacemining.domain.entity.Extraction;

import java.util.List;

public interface ExtractionOperations {
    Extraction registerExtraction(String missionId, String robotId, String oreId,
                                  double quantityKg, double latitude, double longitude,
                                  double altitude, String notes);
    Extraction findById(String extractionId);
    List<Extraction> findAll();
    List<Extraction> findByMissionId(String missionId);
    List<Extraction> findByRobotId(String robotId);
    Extraction updateNotes(String extractionId, String notes);
    void deleteExtraction(String extractionId);
}
