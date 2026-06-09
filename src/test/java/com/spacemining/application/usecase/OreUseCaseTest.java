package com.spacemining.application.usecase;

import com.spacemining.domain.exception.BusinessRuleException;
import com.spacemining.domain.valueobject.OreRarity;
import com.spacemining.support.InMemoryRepositories;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OreUseCaseTest {
    @Test
    void updatesCatalogAndRejectsDuplicateName() {
        var useCase = new OreUseCase(new InMemoryRepositories.Ores());
        var ore = useCase.createOre("Nickel", "Ni", OreRarity.UNCOMMON, new BigDecimal("14"));

        useCase.updateOre(
                ore.getOreId(), "Nickel", "Ni", OreRarity.RARE, new BigDecimal("20"));

        assertEquals(OreRarity.RARE, ore.getRarity());
        assertThrows(BusinessRuleException.class, () ->
                useCase.createOre("Nickel", "Ni", OreRarity.COMMON, BigDecimal.ONE));
    }
}
