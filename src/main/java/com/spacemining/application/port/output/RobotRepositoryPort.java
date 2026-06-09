package com.spacemining.application.port.output;

import com.spacemining.domain.entity.Robot;
import com.spacemining.domain.valueobject.RobotStatus;

import java.util.List;
import java.util.Optional;

/**
 * OUTPUT PORT – RobotRepositoryPort
 * Contrato que o domínio exige para persistir robôs.
 * A implementação fica na camada de infraestrutura.
 * Demonstra: Inversão de dependência (Arquitetura Hexagonal)
 */
public interface RobotRepositoryPort {
    Robot save(Robot robot);
    Optional<Robot> findById(String robotId);
    Optional<Robot> findBySerialNumber(String serialNumber);
    List<Robot> findAll();
    List<Robot> findByStatus(RobotStatus status);
    void deleteById(String robotId);
    boolean existsBySerialNumber(String serialNumber);
}
