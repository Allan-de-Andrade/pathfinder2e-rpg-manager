package com.allan.rpg_manager.application.dtos.character.requests;

import com.allan.rpg_manager.domains.characterDomain.Skill;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;

import java.util.List;
import java.util.Map;

public record UpdateCharacterRequest (
    String name,
    String backstory,
    int level,
    int currentHealth,
    Map<Attribute,Integer> attributes,
    List<Skill> skills
){}
