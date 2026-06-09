package com.spacemining.application.usecase;

import com.spacemining.application.port.input.ExtractionOperations;
import com.spacemining.application.port.output.ExtractionRepositoryPort;
import com.spacemining.application.port.output.MissionRepositoryPort;
import com.spacemining.application.port.output.OreRepositoryPort;
import com.spacemining.application.port.output.RobotRepositoryPort;
import com.spacemining.domain.entity.Extraction;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.entity.Ore;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.service.ExtractionValidationService;
import com.spacemining.domain.valueobject.Coordinate;
import com.spacemining.domain.valueobject.OreQuantity;

import java.util.List;

/**
 * USE CASE – ExtractionUseCase
 * Coordena o registro de eventos de extração, orquestrando
 * ExtractionValidationService e os repositórios necessários.
 */
public class ExtractionUseCase implements ExtractionOperations {

    private final ExtractionRepositoryPort extractionRepository;
    private final MissionRepositoryPort missionRepository;
    private final RobotRepositoryPort robotRepository;
    private final OreRepositoryPort oreRepository;
    private final ExtractionValidationService validationService;

    public ExtractionUseCase(ExtractionRepositoryPort extractionRepository,
                              MissionRepositoryPort missionRepository,
                              RobotRepositoryPort robotRepository,
                              OreRepositoryPort oreRepository,
                              ExtractionValidationService validationService) {
        this.extractionRepository = extractionRepository;
        this.missionRepository = missionRepository;
        this.robotRepository = robotRepository;
        this.oreRepository = oreRepository;
        this.validationService = validationService;
    }

    public Extraction registerExtraction(String missionId, String robotId, String oreId,
                                          double quantityKg, double latitude, double longitude,
                                          double altitude, String notes) {
        Mission mission = missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission", missionId));
        Robot robot = robotRepository.findById(robotId)
                .orElseThrow(() -> new EntityNotFoundException("Robot", robotId));
        Ore ore = oreRepository.findById(oreId)
                .orElseThrow(() -> new EntityNotFoundException("Ore", oreId));

        // Domain service validates business rules
        validationService.validate(mission, robot);

        Extraction extraction = new Extraction(
                missionId, robotId, ore.getOreId(),
                OreQuantity.of(quantityKg),
                new Coordinate(latitude, longitude, altitude),
                notes);

        return extractionRepository.save(extraction);
    }

    public Extraction findById(String id) {
        return extractionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Extraction", id));
    }

    public List<Extraction> findAll() { return extractionRepository.findAll(); }
    public List<Extraction> findByMissionId(String missionId) { return extractionRepository.findByMissionId(missionId); }
    public List<Extraction> findByRobotId(String robotId) { return extractionRepository.findByRobotId(robotId); }

    public Extraction updateNotes(String id, String notes) {
        Extraction extraction = findById(id);
        extraction.setNotes(notes);
        return extractionRepository.save(extraction);
    }

    public void deleteExtraction(String id) {
        extractionRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Extraction", id));
        extractionRepository.deleteById(id);
    }
}
