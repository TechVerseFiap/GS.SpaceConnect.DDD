package com.spacemining.domain.valueobject;

import java.util.Set;

/**
 * VALUE OBJECT – RobotStatus (enum with transition rules)
 * Encapsula o ciclo de vida operacional do robô.
 */
public enum RobotStatus {
    STANDBY {
        @Override public Set<RobotStatus> allowedTransitions() { return Set.of(OPERATING, MAINTENANCE, DECOMMISSIONED); }
    },
    OPERATING {
        @Override public Set<RobotStatus> allowedTransitions() { return Set.of(STANDBY, MAINTENANCE); }
    },
    MAINTENANCE {
        @Override public Set<RobotStatus> allowedTransitions() { return Set.of(STANDBY, DECOMMISSIONED); }
    },
    DECOMMISSIONED {
        @Override public Set<RobotStatus> allowedTransitions() { return Set.of(); }
    };

    public abstract Set<RobotStatus> allowedTransitions();

    public boolean canTransitionTo(RobotStatus target) {
        return allowedTransitions().contains(target);
    }

    public boolean isAvailableForMission() { return this == STANDBY; }
    public boolean isOperating() { return this == OPERATING; }
}
