package com.spacemining.application.port.input;

import com.spacemining.domain.entity.CelestialBody;
import com.spacemining.domain.valueobject.CelestialBodyType;

import java.util.List;

public interface CelestialBodyOperations {
    CelestialBody create(String name, CelestialBodyType type, String description);
    CelestialBody findById(String id);
    List<CelestialBody> findAll();
    CelestialBody update(String id, String name, CelestialBodyType type, String description);
    void delete(String id);
}
