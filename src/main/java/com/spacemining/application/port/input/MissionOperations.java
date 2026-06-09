package com.spacemining.application.port.input;

import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.valueobject.MissionStatus;

import java.time.LocalDate;
import java.util.List;

public interface MissionOperations {
    Mission createMission(String name, String celestialBodyId, LocalDate plannedStartDate, String objectives);
    Mission findById(String missionId);
    List<Mission> findAll();
    List<Mission> findByStatus(MissionStatus status);
    Mission updateMission(String missionId, String name, String objectives);
    Mission assignRobot(String missionId, String robotId);
    Mission startMission(String missionId);
    Mission completeMission(String missionId);
    Mission cancelMission(String missionId);
    void deleteMission(String missionId);
}
