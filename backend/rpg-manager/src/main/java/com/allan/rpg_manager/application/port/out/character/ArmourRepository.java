package com.allan.rpg_manager.application.port.out.character;

import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import java.util.List;
import java.util.Optional;

public interface ArmourRepository {
    List<Armour> findAll();
    Optional<Armour> findById(Long id);
}
