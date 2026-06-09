package com.spacemining.application.port.output;

import com.spacemining.domain.entity.MissionRobotAssignment;
import java.util.List;

/**
 * OUTPUT PORT – MissionRobotRepositoryPort
 * Interface para operações de designação robô-missão.
 */
public interface MissionRobotRepositoryPort {
    MissionRobotAssignment save(MissionRobotAssignment assignment);
    List<MissionRobotAssignment> findByMissionId(String missionId);
    boolean existsByMissionIdAndRobotId(String missionId, String robotId);
    long countByMissionId(String missionId);
    void deleteByMissionId(String missionId);
}
