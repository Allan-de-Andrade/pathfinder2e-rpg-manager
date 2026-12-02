package com.allan.rpg_manager.domains.characterDomain;

import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.services.AttributeRules;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Ancestry;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Bibliography;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.CharacterClass;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class CharacterFactory {

    private final AttributeRules attributeRules;

    public CharacterFactory(AttributeRules attributeRules) {
        this.attributeRules = attributeRules;
    }

    public Character create(
            UUID ownerId,
            String name,
            String backstory,
            int level,
            Map<Attribute,Integer> attributes,
            Attribute primaryAttribute,
            List<Attribute> ancestryFreeBoosts,
            List<SkillType> skillTypes,
            CharacterClass characterClass,
            Ancestry ancestry,
            Bibliography bibliography
    ) {

        if (!characterClass.allowsPrimaryAttribute(primaryAttribute)) {
            throw new IllegalArgumentException("selected primary attribute is not allowed for this class");
        }

        Character character = new Character(
                ownerId,
                name,
                backstory,
                level,
                attributes,
                primaryAttribute,
                ancestry,
                characterClass,
                bibliography
        );

        character.completeCreation(attributeRules,skillTypes,ancestryFreeBoosts);
        return character;
    }

}
