package com.spacemining.console.menu;

import com.spacemining.domain.entity.Alert;
import com.spacemining.domain.entity.CelestialBody;
import com.spacemining.domain.entity.EnvironmentalCondition;
import com.spacemining.domain.entity.Extraction;
import com.spacemining.domain.entity.Mission;
import com.spacemining.domain.entity.Ore;
import com.spacemining.domain.entity.Report;
import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.entity.Telemetry;

final class ConsoleFormatter {
    private ConsoleFormatter() {
    }

    static String format(Object value) {
        return switch (value) {
            case Robot robot -> "[%s] %s | %s | %s | bateria %s Wh | carga %s kg"
                    .formatted(robot.getRobotId(), robot.getSerialNumber(), robot.getModel(),
                            robot.getStatus(), robot.getBatteryCapacityWh(), robot.getPayloadCapacityKg());
            case CelestialBody body -> "[%s] %s | %s | %s"
                    .formatted(body.getId(), body.getName(), body.getType(), body.getDescription());
            case Ore ore -> "[%s] %s | %s | %s | %s/kg"
                    .formatted(ore.getOreId(), ore.getName(), ore.getChemicalComposition(),
                            ore.getRarity(), ore.getEstimatedValuePerKg());
            case Mission mission -> "[%s] %s | %s | corpo %s | inicio %s | %s"
                    .formatted(mission.getMissionId(), mission.getName(), mission.getStatus(),
                            mission.getCelestialBodyId(), mission.getPlannedStartDate(),
                            mission.getObjectives());
            case Extraction extraction -> "[%s] missao %s | robo %s | minerio %s | %s | %s | %s"
                    .formatted(extraction.getExtractionId(), extraction.getMissionId(),
                            extraction.getRobotId(), extraction.getOreId(), extraction.getQuantity(),
                            extraction.getCoordinate(), extraction.getNotes());
            case Telemetry telemetry -> ("[%s] robo %s | missao %s | bateria %s | temp %.2f C | " +
                    "vel %.2f m/s | sinal %.2f dBm | %s")
                    .formatted(telemetry.getTelemetryId(), telemetry.getRobotId(),
                            telemetry.getMissionId(), telemetry.getBatteryLevel(),
                            telemetry.getInternalTempCelsius(), telemetry.getSpeedMps(),
                            telemetry.getSignalStrengthDbm(), telemetry.getOperationalStatus());
            case Alert alert -> "[%s] missao %s | robo %s | %s/%s | resolvido: %s | %s"
                    .formatted(alert.getAlertId(), alert.getMissionId(), alert.getRobotId(),
                            alert.getAlertType(), alert.getSeverity(), alert.isResolved(),
                            alert.getMessage());
            case Report report -> "[%s] missao %s | %s | %s"
                    .formatted(report.getReportId(), report.getMissionId(),
                            report.getStatus(), report.getContentSummary());
            case EnvironmentalCondition condition ->
                    "[%s] missao %s | %s | temp %.2f C | pressao %.2f kPa | " +
                    "radiacao %.2f mSv | vento %.2f m/s"
                    .formatted(condition.getConditionId(), condition.getMissionId(),
                            condition.getCoordinate(), condition.getExternalTempCelsius(),
                            condition.getAtmosphericPressureKpa(),
                            condition.getRadiationLevelMsv(), condition.getWindSpeedMps());
            default -> String.valueOf(value);
        };
    }
}
