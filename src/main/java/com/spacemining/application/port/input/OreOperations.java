package com.spacemining.application.port.input;

import com.spacemining.domain.entity.Ore;
import com.spacemining.domain.valueobject.OreRarity;

import java.math.BigDecimal;
import java.util.List;

public interface OreOperations {
    Ore createOre(String name, String chemicalComposition, OreRarity rarity, BigDecimal valuePerKg);
    Ore findById(String oreId);
    List<Ore> findAll();
    Ore updateOre(String oreId, String name, String composition, OreRarity rarity, BigDecimal valuePerKg);
    void deleteOre(String oreId);
}
