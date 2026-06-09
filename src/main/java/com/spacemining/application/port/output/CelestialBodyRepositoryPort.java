package com.spacemining.application.port.output;

import com.spacemining.domain.entity.CelestialBody;
import java.util.List;
import java.util.Optional;

public interface CelestialBodyRepositoryPort {
    CelestialBody save(CelestialBody celestialBody);
    Optional<CelestialBody> findById(String id);
    List<CelestialBody> findAll();
    void deleteById(String id);
}
