package com.allan.rpg_manager.application.dtos.character;

import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;

public record SkillResponse(
        SkillType type,
        Proficiency proficiency,
        Attribute baseAttribute,
        Integer attributeModifier,
        Integer value
) {
    public SkillResponse(SkillType type, Proficiency proficiency) {
        this(type, proficiency, null, null, null);
    }
}
