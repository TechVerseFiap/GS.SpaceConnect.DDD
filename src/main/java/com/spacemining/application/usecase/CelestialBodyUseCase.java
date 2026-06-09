package com.spacemining.application.usecase;

import com.spacemining.application.port.input.CelestialBodyOperations;
import com.spacemining.application.port.output.CelestialBodyRepositoryPort;
import com.spacemining.application.port.output.MissionRepositoryPort;
import com.spacemining.domain.entity.CelestialBody;
import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.valueobject.CelestialBodyType;

import java.util.List;

public class CelestialBodyUseCase implements CelestialBodyOperations {
    private final CelestialBodyRepositoryPort repository;
    private final MissionRepositoryPort missionRepository;

    public CelestialBodyUseCase(CelestialBodyRepositoryPort repository,
                                MissionRepositoryPort missionRepository) {
        this.repository = repository;
        this.missionRepository = missionRepository;
    }

    @Override
    public CelestialBody create(String name, CelestialBodyType type, String description) {
        ensureUniqueName(name, null);
        return repository.save(new CelestialBody(name, type, description));
    }

    @Override
    public CelestialBody findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("CelestialBody", id));
    }

    @Override
    public List<CelestialBody> findAll() {
        return repository.findAll();
    }

    @Override
    public CelestialBody update(String id, String name, CelestialBodyType type, String description) {
        CelestialBody body = findById(id);
        ensureUniqueName(name, id);
        body.update(name, type, description);
        return repository.save(body);
    }

    @Override
    public void delete(String id) {
        findById(id);
        if (!missionRepository.findByCelestialBodyId(id).isEmpty()) {
            throw new BusinessRuleException("Cannot delete a celestial body used by missions.");
        }
        repository.deleteById(id);
    }

    private void ensureUniqueName(String name, String currentId) {
        boolean duplicate = repository.findAll().stream()
                .anyMatch(body -> body.getName().equalsIgnoreCase(name)
                        && !body.getId().equals(currentId));
        if (duplicate) {
            throw new BusinessRuleException("Celestial body with name [%s] already exists".formatted(name));
        }
    }
}
