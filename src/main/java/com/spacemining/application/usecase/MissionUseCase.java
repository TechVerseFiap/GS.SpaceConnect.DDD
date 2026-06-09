package com.spacemining.application.usecase;

import com.spacemining.application.port.input.MissionOperations;
import com.spacemining.application.port.output.AlertRepositoryPort;
import com.spacemining.application.port.output.CelestialBodyRepositoryPort;
import com.spacemining.application.port.output.MissionRepositoryPort;
import com.spacemining.application.port.output.MissionRobotRepositoryPort;
import com.spacemining.application.port.output.RobotRepositoryPort;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.entity.MissionRobotAssignment;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.service.MissionLifecycleService;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.MissionStatus;
import com.spacemining.domain.valueobject.RobotStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * USE CASE – MissionUseCase
 * Orquestra o ciclo de vida completo das missões.
 * Coordena MissionLifecycleService, robôs e alertas.
 * Demonstra: Casos de Uso DDD, Orquestração de Domain Services
 */
public class MissionUseCase implements MissionOperations {

    private final MissionRepositoryPort missionRepository;
    private final CelestialBodyRepositoryPort celestialBodyRepository;
    private final RobotRepositoryPort robotRepository;
    private final AlertRepositoryPort alertRepository;
    private final MissionRobotRepositoryPort missionRobotRepository;
    private final MissionLifecycleService lifecycleService;

    public MissionUseCase(MissionRepositoryPort missionRepository,
                           CelestialBodyRepositoryPort celestialBodyRepository,
                           RobotRepositoryPort robotRepository,
                           AlertRepositoryPort alertRepository,
                           MissionRobotRepositoryPort missionRobotRepository,
                           MissionLifecycleService lifecycleService) {
        this.missionRepository = missionRepository;
        this.celestialBodyRepository = celestialBodyRepository;
        this.robotRepository = robotRepository;
        this.alertRepository = alertRepository;
        this.missionRobotRepository = missionRobotRepository;
        this.lifecycleService = lifecycleService;
    }

    public Mission createMission(String name, String celestialBodyId, LocalDate plannedStartDate, String objectives) {
        celestialBodyRepository.findById(celestialBodyId)
                .orElseThrow(() -> new EntityNotFoundException("CelestialBody", celestialBodyId));
        Mission mission = new Mission(name, celestialBodyId, plannedStartDate, objectives);
        return missionRepository.save(mission);
    }

    public Mission findById(String missionId) {
        return missionRepository.findById(missionId)
                .orElseThrow(() -> new EntityNotFoundException("Mission", missionId));
    }

    public List<Mission> findAll() { return missionRepository.findAll(); }

    public List<Mission> findByStatus(MissionStatus status) { return missionRepository.findByStatus(status); }

    public Mission updateMission(String missionId, String name, String objectives) {
        Mission mission = findById(missionId);
        if (mission.getStatus().isTerminal()) {
            throw new BusinessRuleException("Cannot update a terminal mission (COMPLETED or CANCELLED).");
        }
        if (name != null) mission.setName(name);
        if (objectives != null) mission.setObjectives(objectives);
        return missionRepository.save(mission);
    }

    public Mission assignRobot(String missionId, String robotId) {
        Mission mission = findById(missionId);
        if (!mission.isPlanned() && !mission.isActive()) {
            throw new BusinessRuleException("Robots can only be assigned to PLANNED or IN_PROGRESS missions.");
        }
        Robot robot = robotRepository.findById(robotId)
                .orElseThrow(() -> new EntityNotFoundException("Robot", robotId));
        if (!robot.isAvailableForMission()) {
            throw new BusinessRuleException("Robot [%s] is not available (status: %s)"
                    .formatted(robot.getSerialNumber(), robot.getStatus()));
        }
        if (missionRobotRepository.existsByMissionIdAndRobotId(missionId, robotId)) {
            throw new BusinessRuleException("Robot is already assigned to this mission.");
        }
        missionRobotRepository.save(MissionRobotAssignment.create(missionId, robotId));
        robot.transitionTo(RobotStatus.OPERATING);
        robotRepository.save(robot);
        return mission;
    }

    public Mission startMission(String missionId) {
        Mission mission = findById(missionId);
        long count = missionRobotRepository.countByMissionId(missionId);
        lifecycleService.startMission(mission, (int) count);
        return missionRepository.save(mission);
    }

    public Mission completeMission(String missionId) {
        Mission mission = findById(missionId);
        long criticalAlerts = alertRepository.countBySeverityAndResolvedAndMissionId(
                AlertSeverity.CRITICAL, false, missionId);
        lifecycleService.completeMission(mission, criticalAlerts);
        releaseRobots(missionId);
        return missionRepository.save(mission);
    }

    public Mission cancelMission(String missionId) {
        Mission mission = findById(missionId);
        lifecycleService.cancelMission(mission);
        releaseRobots(missionId);
        return missionRepository.save(mission);
    }

    private void releaseRobots(String missionId) {
        missionRobotRepository.findByMissionId(missionId).forEach(mr -> {
            robotRepository.findById(mr.robotId()).ifPresent(robot -> {
                if (robot.getStatus().isOperating()) {
                    robot.transitionTo(RobotStatus.STANDBY);
                    robotRepository.save(robot);
                }
            });
        });
    }

    public void deleteMission(String missionId) {
        Mission mission = findById(missionId);
        if (mission.isActive()) {
            throw new BusinessRuleException("Cannot delete an IN_PROGRESS mission. Cancel it first.");
        }
        missionRepository.deleteById(missionId);
    }
}
