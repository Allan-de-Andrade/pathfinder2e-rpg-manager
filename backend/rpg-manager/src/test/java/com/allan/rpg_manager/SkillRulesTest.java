package com.allan.rpg_manager;

import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.Skill;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.services.AttributeRules;
import com.allan.rpg_manager.domains.characterDomain.services.SkillService;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.CharacterClass;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SkillRulesTest {
    private final SkillService skillService = new SkillService(new AttributeRules());

    @Test
    void proficiencyRanksHaveExpectedBonuses() {
        Map<Proficiency, Integer> expected = Map.of(
                Proficiency.UNTRAINED, 0,
                Proficiency.TRAINED, 2,
                Proficiency.EXPERT, 4,
                Proficiency.MASTER, 6,
                Proficiency.LEGENDARY, 8
        );

        expected.forEach((rank, bonus) -> assertEquals(bonus, rank.getBonus(), rank.name()));
    }

    @Test
    void characterHasEverySkillIncludingUntrainedSkillsByDefault() {
        Character character = new Character();
        character.setSkills(skillService.createDefaultSkills());
        Map<SkillType, Skill> skills = character.getSkills();

        assertEquals(SkillType.values().length, skills.size());
        for (SkillType type : SkillType.values()) {
            Skill skill = skills.get(type);
            assertNotNull(skill, "Missing skill: " + type);
            assertEquals(type, skill.getType());
            assertEquals(Proficiency.UNTRAINED, skill.getProficiency(), type.name());
        }
    }

    @Test
    void skillValueUsesProficiencyBonusAndCharacterLevelExceptWhenUntrained() {
        Map<Proficiency, Integer> expected = Map.of(
                Proficiency.UNTRAINED, 2,
                Proficiency.TRAINED, 9,
                Proficiency.EXPERT, 11,
                Proficiency.MASTER, 13,
                Proficiency.LEGENDARY, 15
        );

        expected.forEach((rank, value) -> assertEquals(value, skillService.calculateValue(rank, 2, 5), rank.name()));
    }

    @Test
    void calculatesCorrectAttributeModifierAndValueForEveryCharacterSkill() {
        Character character = new Character();
        character.setLevel(5);
        character.setAttributes(new EnumMap<>(Map.of(
                Attribute.STRENGTH, 8,
                Attribute.DEXTERITY, 10,
                Attribute.CONSTITUTION, 12,
                Attribute.INTELLIGENCE, 14,
                Attribute.WISDOM, 16,
                Attribute.CHARISMA, 18
        )));

        Map<SkillType, Skill> skills = skillService.createDefaultSkills();
        Proficiency[] ranks = Proficiency.values();
        int rankIndex = 0;
        for (SkillType type : SkillType.values()) {
            Proficiency rank = ranks[rankIndex++ % ranks.length];
            skills.put(type, new Skill(type, rank));
        }
        character.setSkills(skills);

        Map<SkillType, SkillService.SkillValue> values = skillService.calculateCharacterSkills(character);
        assertEquals(SkillType.values().length, values.size());
        for (SkillType type : SkillType.values()) {
            SkillService.SkillValue value = values.get(type);
            int score = character.getAttributes().get(type.getAttribute());
            int modifier = (int) Math.floor(score / 2.0 - 5);
            int expectedValue = value.proficiency() == Proficiency.UNTRAINED
                    ? modifier
                    : modifier + value.proficiency().getBonus() + character.getLevel();

            assertEquals(type, value.type());
            assertEquals(type.getAttribute(), value.baseAttribute(), type.name());
            assertEquals(modifier, value.attributeModifier(), type.name());
            assertEquals(expectedValue, value.value(), type.name());
        }
    }

    @Test
    void higherProficiencyIsKeptWhenSourcesOverlap() {
        Map<SkillType, Skill> skills = skillService.createDefaultSkills();
        skillService.applyProficiencies(skills, List.of(new Skill(SkillType.ARCANA, Proficiency.EXPERT)));
        skillService.applyProficiencies(skills, List.of(new Skill(SkillType.ARCANA, Proficiency.TRAINED)));

        assertEquals(Proficiency.EXPERT, skills.get(SkillType.ARCANA).getProficiency());
    }

    @Test
    void extraSkillChoicesUseIntelligenceModifierAndNeverGoBelowZero() {
        CharacterClass characterClass = new CharacterClass(1L, "Test", "", List.of(), 8,
                List.of(), false, List.of(), 3, Collections.emptyMap());

        assertEquals(5, skillService.calculateExtraSkillsAvailable(characterClass,
                Map.of(Attribute.INTELLIGENCE, 14)));
        assertEquals(0, skillService.calculateExtraSkillsAvailable(characterClass,
                Map.of(Attribute.INTELLIGENCE, 4)));
    }

    @Test
    void classSkillChoicesTrainSkillsWithoutDowngradingAndOnlyCheckChoiceCount() {
        Map<SkillType, Skill> skills = skillService.createDefaultSkills();
        skills.put(SkillType.ARCANA, new Skill(SkillType.ARCANA, Proficiency.EXPERT));

        skillService.applyClassSkills(skills, List.of(SkillType.ARCANA, SkillType.ATHLETICS), 2);

        assertEquals(Proficiency.EXPERT, skills.get(SkillType.ARCANA).getProficiency());
        assertEquals(Proficiency.TRAINED, skills.get(SkillType.ATHLETICS).getProficiency());
        skillService.applyClassSkills(skills, List.of(SkillType.ARCANA, SkillType.ARCANA), 2);
        assertEquals(Proficiency.EXPERT, skills.get(SkillType.ARCANA).getProficiency());
        assertThrows(IllegalArgumentException.class,
                () -> skillService.applyClassSkills(skills, List.of(SkillType.ARCANA), 2));
    }
}
