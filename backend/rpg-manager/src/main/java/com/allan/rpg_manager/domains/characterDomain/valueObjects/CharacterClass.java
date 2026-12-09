package com.allan.rpg_manager.domains.characterDomain.valueObjects;

import java.util.List;
import java.util.Map;

import com.allan.rpg_manager.domains.characterDomain.Skill;
import com.allan.rpg_manager.domains.characterDomain.Talent;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;
import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;

public record CharacterClass(
        Long id,
    String name,
    String description,
    List<Talent> talents,
    Integer healthPoints,
    Attribute primaryAttribute,
    List<Attribute> primaryAttributeOptions,
    boolean freePrimaryAttribute,
    List<Skill> fixedSkills,
    Integer skillsExtra,
    Map<ArmourCategory, Proficiency> armourProficiencies
) {
    public Proficiency armourProficiency(ArmourCategory category) {
        return armourProficiencies == null
                ? Proficiency.UNTRAINED
                : armourProficiencies.getOrDefault(category, Proficiency.UNTRAINED);
    }

    public List<Attribute> allowedPrimaryAttributes() {
        if (freePrimaryAttribute) return List.of(Attribute.values());
        return primaryAttributeOptions == null || primaryAttributeOptions.isEmpty()
                ? primaryAttribute == null ? List.of() : List.of(primaryAttribute)
                : primaryAttributeOptions;
    }

    public boolean allowsPrimaryAttribute(Attribute selected) {
        return selected == null || !allowedPrimaryAttributes().contains(selected);
    }
}
