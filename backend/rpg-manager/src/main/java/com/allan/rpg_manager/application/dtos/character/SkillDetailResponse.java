package com.allan.rpg_manager.application.dtos.character;

import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;

public record SkillDetailResponse(
        SkillType type,
        Attribute baseAttribute,
        int attributeModifier,
        int value,
        boolean trained
) {
}
