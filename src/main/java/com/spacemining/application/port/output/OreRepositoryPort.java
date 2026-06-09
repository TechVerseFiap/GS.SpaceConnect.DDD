package com.spacemining.application.port.output;

import com.spacemining.domain.entity.Ore;
import java.util.List;
import java.util.Optional;

public interface OreRepositoryPort {
    Ore save(Ore ore);
    Optional<Ore> findById(String oreId);
    Optional<Ore> findByName(String name);
    List<Ore> findAll();
    void deleteById(String oreId);
}
