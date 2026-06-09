package com.spacemining.support;

import com.spacemining.application.port.output.AlertRepositoryPort;
import com.spacemining.application.port.output.CelestialBodyRepositoryPort;
import com.spacemining.application.port.output.EnvironmentalConditionRepositoryPort;
import com.spacemining.application.port.output.ExtractionRepositoryPort;
import com.spacemining.application.port.output.MissionRepositoryPort;
import com.spacemining.application.port.output.MissionRobotRepositoryPort;
import com.spacemining.application.port.output.OreRepositoryPort;
import com.spacemining.application.port.output.ReportRepositoryPort;
import com.spacemining.application.port.output.RobotRepositoryPort;
import com.spacemining.application.port.output.TelemetryRepositoryPort;
import com.spacemining.domain.entity.Alert;
import com.spacemining.domain.entity.CelestialBody;
import com.spacemining.domain.entity.EnvironmentalCondition;
import com.spacemining.domain.entity.Extraction;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.entity.MissionRobotAssignment;
import com.spacemining.domain.entity.Ore;
import com.spacemining.domain.entity.Report;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.entity.Telemetry;
import com.spacemining.domain.valueobject.AlertSeverity;
import com.spacemining.domain.valueobject.MissionStatus;
import com.spacemining.domain.valueobject.RobotStatus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryRepositories {
    private InMemoryRepositories() {
    }

    public static class Robots implements RobotRepositoryPort {
        private final Map<String, Robot> values = new LinkedHashMap<>();

        public Robot save(Robot value) { values.put(value.getRobotId(), value); return value; }
        public Optional<Robot> findById(String id) { return Optional.ofNullable(values.get(id)); }
        public Optional<Robot> findBySerialNumber(String serial) {
            return values.values().stream().filter(value -> value.getSerialNumber().equals(serial)).findFirst();
        }
        public List<Robot> findAll() { return List.copyOf(values.values()); }
        public List<Robot> findByStatus(RobotStatus status) {
            return values.values().stream().filter(value -> value.getStatus() == status).toList();
        }
        public void deleteById(String id) { values.remove(id); }
        public boolean existsBySerialNumber(String serial) { return findBySerialNumber(serial).isPresent(); }
    }

    public static class CelestialBodies implements CelestialBodyRepositoryPort {
        private final Map<String, CelestialBody> values = new LinkedHashMap<>();

        public CelestialBody save(CelestialBody value) { values.put(value.getId(), value); return value; }
        public Optional<CelestialBody> findById(String id) { return Optional.ofNullable(values.get(id)); }
        public List<CelestialBody> findAll() { return List.copyOf(values.values()); }
        public void deleteById(String id) { values.remove(id); }
    }

    public static class Missions implements MissionRepositoryPort {
        private final Map<String, Mission> values = new LinkedHashMap<>();

        public Mission save(Mission value) { values.put(value.getMissionId(), value); return value; }
        public Optional<Mission> findById(String id) { return Optional.ofNullable(values.get(id)); }
        public List<Mission> findAll() { return List.copyOf(values.values()); }
        public List<Mission> findByStatus(MissionStatus status) {
            return values.values().stream().filter(value -> value.getStatus() == status).toList();
        }
        public List<Mission> findByCelestialBodyId(String bodyId) {
            return values.values().stream()
                    .filter(value -> value.getCelestialBodyId().equals(bodyId)).toList();
        }
        public void deleteById(String id) { values.remove(id); }
    }

    public static class Assignments implements MissionRobotRepositoryPort {
        private final Map<String, MissionRobotAssignment> values = new LinkedHashMap<>();

        public MissionRobotAssignment save(MissionRobotAssignment value) {
            values.put(value.assignmentId(), value);
            return value;
        }
        public List<MissionRobotAssignment> findByMissionId(String missionId) {
            return values.values().stream()
                    .filter(value -> value.missionId().equals(missionId)).toList();
        }
        public boolean existsByMissionIdAndRobotId(String missionId, String robotId) {
            return values.values().stream().anyMatch(value ->
                    value.missionId().equals(missionId) && value.robotId().equals(robotId));
        }
        public long countByMissionId(String missionId) { return findByMissionId(missionId).size(); }
        public void deleteByMissionId(String missionId) {
            values.values().removeIf(value -> value.missionId().equals(missionId));
        }
    }

    public static class Ores implements OreRepositoryPort {
        private final Map<String, Ore> values = new LinkedHashMap<>();

        public Ore save(Ore value) { values.put(value.getOreId(), value); return value; }
        public Optional<Ore> findById(String id) { return Optional.ofNullable(values.get(id)); }
        public Optional<Ore> findByName(String name) {
            return values.values().stream().filter(value -> value.getName().equalsIgnoreCase(name)).findFirst();
        }
        public List<Ore> findAll() { return List.copyOf(values.values()); }
        public void deleteById(String id) { values.remove(id); }
    }

    public static class Extractions implements ExtractionRepositoryPort {
        private final Map<String, Extraction> values = new LinkedHashMap<>();

        public Extraction save(Extraction value) { values.put(value.getExtractionId(), value); return value; }
        public Optional<Extraction> findById(String id) { return Optional.ofNullable(values.get(id)); }
        public List<Extraction> findAll() { return List.copyOf(values.values()); }
        public List<Extraction> findByMissionId(String missionId) {
            return values.values().stream().filter(value -> value.getMissionId().equals(missionId)).toList();
        }
        public List<Extraction> findByRobotId(String robotId) {
            return values.values().stream().filter(value -> value.getRobotId().equals(robotId)).toList();
        }
        public void deleteById(String id) { values.remove(id); }
    }

    public static class Telemetries implements TelemetryRepositoryPort {
        private final Map<String, Telemetry> values = new LinkedHashMap<>();

        public Telemetry save(Telemetry value) { values.put(value.getTelemetryId(), value); return value; }
        public Optional<Telemetry> findById(String id) { return Optional.ofNullable(values.get(id)); }
        public List<Telemetry> findAll() { return List.copyOf(values.values()); }
        public List<Telemetry> findByRobotId(String robotId) {
            return values.values().stream().filter(value -> value.getRobotId().equals(robotId)).toList();
        }
        public List<Telemetry> findByMissionId(String missionId) {
            return values.values().stream().filter(value -> value.getMissionId().equals(missionId)).toList();
        }
        public void deleteById(String id) { values.remove(id); }
    }

    public static class Alerts implements AlertRepositoryPort {
        private final Map<String, Alert> values = new LinkedHashMap<>();

        public Alert save(Alert value) { values.put(value.getAlertId(), value); return value; }
        public Optional<Alert> findById(String id) { return Optional.ofNullable(values.get(id)); }
        public List<Alert> findAll() { return List.copyOf(values.values()); }
        public List<Alert> findByMissionId(String missionId) {
            return values.values().stream().filter(value -> value.getMissionId().equals(missionId)).toList();
        }
        public List<Alert> findByResolved(boolean resolved) {
            return values.values().stream().filter(value -> value.isResolved() == resolved).toList();
        }
        public long countBySeverityAndResolvedAndMissionId(
                AlertSeverity severity, boolean resolved, String missionId) {
            return values.values().stream().filter(value ->
                    value.getSeverity() == severity
                            && value.isResolved() == resolved
                            && value.getMissionId().equals(missionId)).count();
        }
        public void deleteById(String id) { values.remove(id); }
    }

    public static class Reports implements ReportRepositoryPort {
        private final Map<String, Report> values = new LinkedHashMap<>();

        public Report save(Report value) { values.put(value.getReportId(), value); return value; }
        public Optional<Report> findById(String id) { return Optional.ofNullable(values.get(id)); }
        public List<Report> findAll() { return List.copyOf(values.values()); }
        public List<Report> findByMissionId(String missionId) {
            return values.values().stream().filter(value -> value.getMissionId().equals(missionId)).toList();
        }
        public void deleteById(String id) { values.remove(id); }
    }

    public static class Conditions implements EnvironmentalConditionRepositoryPort {
        private final Map<String, EnvironmentalCondition> values = new LinkedHashMap<>();

        public EnvironmentalCondition save(EnvironmentalCondition value) {
            values.put(value.getConditionId(), value);
            return value;
        }
        public Optional<EnvironmentalCondition> findById(String id) {
            return Optional.ofNullable(values.get(id));
        }
        public List<EnvironmentalCondition> findAll() { return List.copyOf(values.values()); }
        public List<EnvironmentalCondition> findByMissionId(String missionId) {
            return values.values().stream().filter(value -> value.getMissionId().equals(missionId)).toList();
        }
        public void deleteById(String id) { values.remove(id); }
    }
}
