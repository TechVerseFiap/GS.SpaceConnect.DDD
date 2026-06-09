package com.spacemining.domain.valueobject;

import java.util.Set;

/**
 * VALUE OBJECT – MissionStatus (enum with transition rules)
 * Encapsula o ciclo de vida da missão e valida transições permitidas.
 * Demonstra: Encapsulamento de regras de negócio
 */
public enum MissionStatus {
    PLANNED {
        @Override public Set<MissionStatus> allowedTransitions() { return Set.of(IN_PROGRESS, CANCELLED); }
    },
    IN_PROGRESS {
        @Override public Set<MissionStatus> allowedTransitions() { return Set.of(COMPLETED, CANCELLED); }
    },
    COMPLETED {
        @Override public Set<MissionStatus> allowedTransitions() { return Set.of(); }
    },
    CANCELLED {
        @Override public Set<MissionStatus> allowedTransitions() { return Set.of(); }
    };

    public abstract Set<MissionStatus> allowedTransitions();

    public boolean canTransitionTo(MissionStatus target) {
        return allowedTransitions().contains(target);
    }

    public boolean isActive() { return this == IN_PROGRESS; }
    public boolean isTerminal() { return this == COMPLETED || this == CANCELLED; }
}
