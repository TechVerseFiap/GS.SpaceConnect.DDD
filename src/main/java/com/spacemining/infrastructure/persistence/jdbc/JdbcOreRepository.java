package com.spacemining.infrastructure.persistence.jdbc;

import com.spacemining.application.port.output.OreRepositoryPort;
import com.spacemining.domain.entity.Ore;
import com.spacemining.domain.valueobject.OreRarity;
import com.spacemining.infrastructure.database.DatabaseConnectionFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcOreRepository extends JdbcRepositorySupport implements OreRepositoryPort {
    private static final String COLUMNS =
            "ore_id, name, chemical_composition, rarity, estimated_value_per_kg";

    public JdbcOreRepository(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory);
    }

    @Override
    public Ore save(Ore ore) {
        execute("""
                MERGE INTO ore (%s) KEY(ore_id) VALUES (?, ?, ?, ?, ?)
                """.formatted(COLUMNS), statement -> {
            statement.setString(1, ore.getOreId());
            statement.setString(2, ore.getName());
            statement.setString(3, ore.getChemicalComposition());
            statement.setString(4, ore.getRarity().name());
            statement.setBigDecimal(5, ore.getEstimatedValuePerKg());
        });
        return ore;
    }

    @Override
    public Optional<Ore> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM ore WHERE ore_id = ?",
                statement -> statement.setString(1, id), this::map);
    }

    @Override
    public Optional<Ore> findByName(String name) {
        return queryOne("SELECT " + COLUMNS + " FROM ore WHERE LOWER(name) = LOWER(?)",
                statement -> statement.setString(1, name), this::map);
    }

    @Override
    public List<Ore> findAll() {
        return query("SELECT " + COLUMNS + " FROM ore ORDER BY name", statement -> {}, this::map);
    }

    @Override
    public void deleteById(String id) {
        execute("DELETE FROM ore WHERE ore_id = ?", statement -> statement.setString(1, id));
    }

    private Ore map(ResultSet resultSet) throws SQLException {
        return new Ore(
                resultSet.getString("ore_id"),
                resultSet.getString("name"),
                resultSet.getString("chemical_composition"),
                OreRarity.valueOf(resultSet.getString("rarity")),
                resultSet.getBigDecimal("estimated_value_per_kg"));
    }
}
