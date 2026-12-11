package com.allan.rpg_manager.domains.characterDomain.services;

import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.Skill;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.CharacterClass;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class SkillService {
    private final AttributeRules attributeRules;

    public SkillService(AttributeRules attributeRules) {
        this.attributeRules = attributeRules;
    }

    public record SkillValue(SkillType type, Proficiency proficiency, Attribute baseAttribute,
                             int attributeModifier, int value) {}

    public Map<SkillType, Skill> createDefaultSkills() {
        Map<SkillType, Skill> skills = new EnumMap<>(SkillType.class);
        for (SkillType type : SkillType.values()) {
            skills.put(type, new Skill(type, Proficiency.UNTRAINED));
        }
        return skills;
    }

    public void applyProficiencies(Map<SkillType, Skill> characterSkills, List<Skill> proficiencies) {
        if (proficiencies == null) return;
        for (Skill proficiency : proficiencies) {
            Skill current = characterSkills.get(proficiency.getType());
            if (current == null || proficiency.getProficiency().ordinal() > current.getProficiency().ordinal()) {
                characterSkills.put(proficiency.getType(), new Skill(proficiency.getType(), proficiency.getProficiency()));
            }
        }
    }

    public void applyClassSkills(Map<SkillType, Skill> characterSkills, List<SkillType> selectedSkills,
                                 int availableChoices) {

        if (selectedSkills.size() != availableChoices) {
            throw new IllegalArgumentException("extra skills need to be " + availableChoices + " skills");
        }
        List<Skill> trainedSkills = selectedSkills.stream()
                .map(type -> new Skill(type, Proficiency.TRAINED))
                .toList();
        applyProficiencies(characterSkills, trainedSkills);
    }

    public int calculateExtraSkillsAvailable(CharacterClass characterClass, Map<Attribute, Integer> attributes) {
        int available = characterClass.skillsExtra() + attributeRules.calculateModifier(attributes.get(Attribute.INTELLIGENCE));
        return Math.max(0, available);
    }

    public Map<SkillType, SkillValue> calculateCharacterSkills(Character character) {
        Map<SkillType, SkillValue> values = new EnumMap<>(SkillType.class);
        character.getSkills().forEach((type, skill) -> {
            Attribute baseAttribute = type.getAttribute();
            int modifier = attributeRules.calculateModifier(character.getAttributes().get(baseAttribute));
            int value = calculateValue(skill.getProficiency(), modifier, character.getLevel());
            values.put(type, new SkillValue(type, skill.getProficiency(), baseAttribute, modifier, value));
        });
        return values;
    }

    public int calculateValue(Proficiency proficiency, int attributeModifier, int level) {
        return proficiency == Proficiency.UNTRAINED
                ? attributeModifier
                : attributeModifier + proficiency.getBonus() + level;
    }
}
