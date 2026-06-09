package com.spacemining.application.usecase;

import com.spacemining.application.port.input.OreOperations;
import com.spacemining.application.port.output.OreRepositoryPort;
import com.spacemining.domain.entity.Ore;
import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.exception.EntityNotFoundException;
import com.spacemining.domain.valueobject.OreRarity;

import java.math.BigDecimal;
import java.util.List;

public class OreUseCase implements OreOperations {

    private final OreRepositoryPort oreRepository;

    public OreUseCase(OreRepositoryPort oreRepository) { this.oreRepository = oreRepository; }

    public Ore createOre(String name, String chemicalComposition, OreRarity rarity, BigDecimal valuePerKg) {
        if (oreRepository.findByName(name).isPresent()) {
            throw new BusinessRuleException("Ore with name [%s] already exists".formatted(name));
        }
        return oreRepository.save(new Ore(name, chemicalComposition, rarity, valuePerKg));
    }

    public Ore findById(String id) {
        return oreRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Ore", id));
    }

    public List<Ore> findAll() { return oreRepository.findAll(); }

    public Ore updateOre(String id, String name, String composition,
                         OreRarity rarity, BigDecimal newValuePerKg) {
        Ore ore = findById(id);
        ore.updateCatalog(name, composition, rarity, newValuePerKg);
        return oreRepository.save(ore);
    }

    public void deleteOre(String id) {
        oreRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Ore", id));
        oreRepository.deleteById(id);
    }
}
