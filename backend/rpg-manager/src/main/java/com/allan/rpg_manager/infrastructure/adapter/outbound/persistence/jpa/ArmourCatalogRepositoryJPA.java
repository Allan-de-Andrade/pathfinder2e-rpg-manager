package com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.jpa;

import com.allan.rpg_manager.infrastructure.adapter.outbound.entity.character.ArmourCatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArmourCatalogRepositoryJPA extends JpaRepository<ArmourCatalogEntity, Long> { }
