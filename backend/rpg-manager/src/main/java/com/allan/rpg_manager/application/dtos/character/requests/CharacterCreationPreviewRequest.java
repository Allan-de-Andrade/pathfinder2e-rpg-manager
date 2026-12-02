package com.allan.rpg_manager.application.dtos.character.requests;

import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;

import java.util.List;
import java.util.Map;

public record CharacterCreationPreviewRequest(
        Map<Attribute, Integer> attributes,
        Long classId,
        Long ancestryId,
        Long bibliographyId,
        Attribute primaryAttribute,
        List<Attribute> ancestryFreeBoosts
) {
}
