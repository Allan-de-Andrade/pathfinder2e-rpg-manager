package com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.impl.character;

import com.allan.rpg_manager.application.port.out.character.ArmourRepository;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.jpa.ArmourCatalogRepositoryJPA;
import com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.mapper.ArmourMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ArmourRepositoryImpl implements ArmourRepository {
    private final ArmourCatalogRepositoryJPA repository;
    private final ArmourMapper mapper;
    public ArmourRepositoryImpl(ArmourCatalogRepositoryJPA repository, ArmourMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }
    public List<Armour> findAll() { return repository.findAll().stream().map(mapper::toDomain).toList(); }
    public Optional<Armour> findById(Long id) { return repository.findById(id).map(mapper::toDomain); }
}
