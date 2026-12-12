package com.allan.rpg_manager.infrastructure.adapter.outbound.persistence;

import com.allan.rpg_manager.domains.characterDomain.enums.*;
import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.infrastructure.adapter.outbound.entity.character.*;
import com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.jpa.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

/** Seeds a small Pathfinder 2e Core Rulebook sample for a fresh database. */
@Configuration
public class CharacterOptionsSeed {
    @Bean
    CommandLineRunner seedCharacterOptions(TalentRepositoryJPA talents,
                                            CharacterClassRepositoryJPA classes,
                                            BibliographyRepositoryJPA bibliographies,
                                            AncestryRepositoryJPA ancestries,
                                            ArmourCatalogRepositoryJPA armours) {
        return args -> {
            if (talents.count() == 0) {
                talents.saveAll(List.of(
                        talent("Power Attack", "Make a particularly powerful melee Strike that deals one additional weapon damage die.", 1),
                        talent("Twin Weapon Assault", "Make two Strikes, one with each melee weapon, applying multiple attack penalties normally.", 1),
                        talent("Battle Medic", "Use Medicine to treat wounds in combat with reduced activity time.", 1)
                ));
            }
            if (classes.count() == 0) {
                classes.saveAll(List.of(
                        characterClass("Fighter", "A weapon and combat specialist. Athletics is a fixed trained skill; choose additional skills according to class rules.", 10, Attribute.STRENGTH, List.of(Attribute.STRENGTH, Attribute.DEXTERITY), false, Map.of(SkillType.ATHLETICS, Proficiency.TRAINED), 3),
                        characterClass("Rogue", "A versatile skill expert who strikes with precision. Stealth or Thievery are common trained skills; choose others according to class rules.", 8, Attribute.DEXTERITY, List.of(Attribute.DEXTERITY), true, Map.of(SkillType.STEALTH, Proficiency.TRAINED), 4),
                        characterClass("Cleric", "A divine spellcaster devoted to a deity. Religion is a trained class skill.", 8, Attribute.WISDOM, List.of(Attribute.WISDOM), false, Map.of(SkillType.RELIGION, Proficiency.TRAINED), 2)
                ));
            }
            syncArmourProficiencies(classes);
            syncPrimaryAttributeChoices(classes);
            if (bibliographies.count() == 0) {
                bibliographies.saveAll(List.of(
                        bibliography("Acolyte", "You served in a temple and studied a religious tradition.", SkillType.RELIGION, Attribute.INTELLIGENCE, Attribute.WISDOM),
                        bibliography("Artisan", "You learned a trade and can assess materials and handiwork.", SkillType.CRAFTING, Attribute.STRENGTH, Attribute.INTELLIGENCE),
                        bibliography("Criminal", "You lived in the underworld and learned to go unnoticed.", SkillType.STEALTH, Attribute.DEXTERITY, Attribute.INTELLIGENCE)
                ));
            }
            if (ancestries.count() == 0) {
                ancestries.saveAll(List.of(
                        ancestry("Human", AncestrySize.MEDIUM, 25, 8, List.of(Language.TADALANO), List.of(Language.ANÃO, Language.ELFICO, Language.GNOMO, Language.HALFLING, Language.ORC), List.of(), 2, null),
                        ancestry("Dwarf", AncestrySize.MEDIUM, 20, 10, List.of(Language.TADALANO, Language.ANÃO), List.of(Language.GNOMO, Language.ORC, Language.KELISH), List.of(Attribute.CONSTITUTION, Attribute.WISDOM), 1, Attribute.CHARISMA),
                        ancestry("Elf", AncestrySize.MEDIUM, 30, 6, List.of(Language.TADALANO, Language.ELFICO), List.of(Language.GNOMO, Language.ORC, Language.DRACONICO), List.of(Attribute.DEXTERITY, Attribute.INTELLIGENCE), 1, Attribute.CONSTITUTION),
                        ancestry("Orc", AncestrySize.MEDIUM, 25, 10, List.of(Language.TADALANO, Language.ORC), List.of(Language.ANÃO, Language.ELFICO, Language.GNOMO, Language.HALFLING), List.of(), 2, null)
                ));
            }
            if (armours.count() == 0) {
                armours.saveAll(List.of(
                        armour("Padded Armor", ArmourCategory.LIGHT, 1, 3, 10, 0, 1, 2, Money.MoneyCategory.SILVER),
                        armour("Leather Armor", ArmourCategory.LIGHT, 1, 4, 10, 0, 1, 2, Money.MoneyCategory.GOLD),
                        armour("Studded Leather", ArmourCategory.LIGHT, 2, 3, 12, 0, 1, 3, Money.MoneyCategory.GOLD),
                        armour("Chain Shirt", ArmourCategory.LIGHT, 2, 3, 12, 0, 1, 5, Money.MoneyCategory.GOLD),
                        armour("Hide Armor", ArmourCategory.MEDIUM, 3, 2, 14, -5, 2, 2, Money.MoneyCategory.GOLD),
                        armour("Chain Mail", ArmourCategory.MEDIUM, 4, 1, 14, -5, 2, 6, Money.MoneyCategory.GOLD),
                        armour("Breastplate", ArmourCategory.MEDIUM, 4, 1, 14, 0, 2, 8, Money.MoneyCategory.GOLD),
                        armour("Half Plate", ArmourCategory.HEAVY, 5, 1, 16, -10, 3, 18, Money.MoneyCategory.GOLD),
                        armour("Full Plate", ArmourCategory.HEAVY, 6, 0, 18, -10, 4, 30, Money.MoneyCategory.GOLD)
                ));
            }
            translateLegacyCatalog(talents, classes, bibliographies, ancestries);
            syncFlexibleBoostExamples(ancestries);
        };
    }

    private static TalentEntity talent(String name, String description, int level) {
        TalentEntity e = new TalentEntity(); e.setName(name); e.setDescription(description); e.setLevelRequired(level); return e;
    }

    private static ArmourCatalogEntity armour(String name, ArmourCategory category, int bonus, int maxDex,
                                               int strength, int speedPenalty, int bulk, int price,
                                               Money.MoneyCategory denomination) {
        ArmourCatalogEntity entity = new ArmourCatalogEntity();
        entity.setName(name); entity.setCategory(category); entity.setBonusCA(bonus);
        entity.setMaxDexBonus(maxDex); entity.setStrengthNeeded(strength); entity.setSpeedDebuffer(speedPenalty);
        entity.setBulk(bulk); entity.setPrice(price); entity.setDenomination(denomination);
        return entity;
    }

    private static void translateLegacyCatalog(TalentRepositoryJPA talents,
                                               CharacterClassRepositoryJPA classes,
                                               BibliographyRepositoryJPA bibliographies,
                                               AncestryRepositoryJPA ancestries) {
        talents.findAll().forEach(talent -> {
            switch (talent.getName()) {
                case "Ataque Poderoso" -> { talent.setName("Power Attack"); talent.setDescription("Make a particularly powerful melee Strike that deals one additional weapon damage die."); }
                case "Ataque com Duas Armas" -> { talent.setName("Twin Weapon Assault"); talent.setDescription("Make two Strikes, one with each melee weapon, applying multiple attack penalties normally."); }
                case "Curandeiro de Combate" -> { talent.setName("Battle Medic"); talent.setDescription("Use Medicine to treat wounds in combat with reduced activity time."); }
                default -> { return; }
            }
            talents.save(talent);
        });
        classes.findAll().forEach(characterClass -> {
            switch (characterClass.getName()) {
                case "Guerreiro" -> { characterClass.setName("Fighter"); characterClass.setDescription("A weapon and combat specialist. Athletics is a fixed trained skill; choose additional skills according to class rules."); }
                case "Ladino" -> { characterClass.setName("Rogue"); characterClass.setDescription("A versatile skill expert who strikes with precision. Stealth or Thievery are common trained skills; choose others according to class rules."); }
                case "Clérigo", "ClÃ©rigo" -> { characterClass.setName("Cleric"); characterClass.setDescription("A divine spellcaster devoted to a deity. Religion is a trained class skill."); }
                default -> { return; }
            }
            classes.save(characterClass);
        });
        bibliographies.findAll().forEach(background -> {
            switch (background.getName()) {
                case "Acólito", "AcÃ³lito" -> { background.setName("Acolyte"); background.setDescription("You served in a temple and studied a religious tradition."); }
                case "Artesão", "ArtesÃ£o" -> { background.setName("Artisan"); background.setDescription("You learned a trade and can assess materials and handiwork."); }
                case "Criminoso" -> { background.setName("Criminal"); background.setDescription("You lived in the underworld and learned to go unnoticed."); }
                default -> { return; }
            }
            bibliographies.save(background);
        });
        ancestries.findAll().forEach(ancestry -> {
            switch (ancestry.getName()) {
                case "Humano" -> ancestry.setName("Human");
                case "Anão", "AnÃ£o" -> ancestry.setName("Dwarf");
                case "Elfo" -> ancestry.setName("Elf");
                default -> { return; }
            }
            ancestries.save(ancestry);
        });
    }

    private static ClassEntity characterClass(String name, String description, int hp, Attribute key,
                                               List<Attribute> keyOptions, boolean freeKey,
                                               Map<SkillType, Proficiency> skills, int extra) {
        ClassEntity e = new ClassEntity(); e.setName(name); e.setDescription(description);
        e.setHealthPoints(hp); e.setPrimaryAttribute(key); e.setPrimaryAttributeOptions(keyOptions);
        e.setFreePrimaryAttribute(freeKey); e.setFixedSkills(skills); e.setSkillsExtra(extra); return e;
    }

    private static BibliographyEntity bibliography(String name, String description, SkillType skill,
                                                    Attribute fixed, Attribute free) {
        BibliographyEntity e = new BibliographyEntity(); e.setName(name); e.setDescription(description);
        e.setSkills(Map.of(skill, Proficiency.TRAINED)); e.setAttributesFixedBuffer(List.of(fixed));
        e.setAttributeFreeBuffer(free); return e;
    }

    private static AncestryEntity ancestry(String name, AncestrySize size, int speed, int hp,
                                           List<Language> defaults, List<Language> optional,
                                           List<Attribute> boosts, int freeBoosts, Attribute flaw) {
        AncestryEntity e = new AncestryEntity(); e.setName(name); e.setSize(size); e.setSpeed(speed);
        e.setHealthPoints(hp); e.setLanguagesDefault(defaults); e.setLanguagesOptional(optional);
        e.setAttributesBonus(boosts); e.setAttributeFreeBoosts(freeBoosts); e.setAttributeDebuffer(flaw); e.setTalents(List.of()); return e;
    }

    private static void syncFlexibleBoostExamples(AncestryRepositoryJPA ancestries) {
        List<AncestryEntity> current = ancestries.findAll();
        current.stream().filter(item -> "Human".equalsIgnoreCase(item.getName())).findFirst().ifPresent(human -> {
            human.setAttributesBonus(List.of());
            human.setAttributeFreeBoosts(2);
            ancestries.save(human);
        });
        current.stream().filter(item -> "Dwarf".equalsIgnoreCase(item.getName())).findFirst().ifPresent(dwarf -> {
            dwarf.setAttributeFreeBoosts(1);
            ancestries.save(dwarf);
        });
        current.stream().filter(item -> "Elf".equalsIgnoreCase(item.getName())).findFirst().ifPresent(elf -> {
            elf.setAttributeFreeBoosts(1);
            ancestries.save(elf);
        });

        var orc = current.stream().filter(item -> "Orc".equalsIgnoreCase(item.getName())).findFirst();
        if (orc.isPresent()) {
            orc.get().setAttributesBonus(List.of());
            orc.get().setAttributeFreeBoosts(2);
            ancestries.save(orc.get());
        } else {
            ancestries.save(ancestry("Orc", AncestrySize.MEDIUM, 25, 10,
                    List.of(Language.TADALANO, Language.ORC),
                    List.of(Language.ANÃO, Language.ELFICO, Language.GNOMO, Language.HALFLING),
                    List.of(), 2, null));
        }
    }

    private static void syncPrimaryAttributeChoices(CharacterClassRepositoryJPA classes) {
        classes.findAll().forEach(characterClass -> {
            switch (characterClass.getName()) {
                case "Fighter" -> {
                    characterClass.setPrimaryAttribute(Attribute.STRENGTH);
                    characterClass.setPrimaryAttributeOptions(List.of(Attribute.STRENGTH, Attribute.DEXTERITY));
                    characterClass.setFreePrimaryAttribute(false);
                }
                case "Rogue" -> {
                    characterClass.setPrimaryAttribute(Attribute.DEXTERITY);
                    characterClass.setPrimaryAttributeOptions(List.of(Attribute.DEXTERITY));
                    characterClass.setFreePrimaryAttribute(true);
                }
                case "Cleric" -> {
                    characterClass.setPrimaryAttribute(Attribute.WISDOM);
                    characterClass.setPrimaryAttributeOptions(List.of(Attribute.WISDOM));
                    characterClass.setFreePrimaryAttribute(false);
                }
                default -> { }
            }
            if (List.of("Fighter", "Rogue", "Cleric").contains(characterClass.getName())) {
                classes.save(characterClass);
            }
        });
    }

    private static void syncArmourProficiencies(CharacterClassRepositoryJPA classes) {
        classes.findAll().forEach(characterClass -> {
            Map<ArmourCategory, Proficiency> proficiencies = switch (characterClass.getName()) {
                case "Fighter" -> Map.of(
                        ArmourCategory.UNARMOURED, Proficiency.TRAINED,
                        ArmourCategory.LIGHT, Proficiency.TRAINED,
                        ArmourCategory.MEDIUM, Proficiency.TRAINED,
                        ArmourCategory.HEAVY, Proficiency.TRAINED
                );
                case "Rogue" -> Map.of(
                        ArmourCategory.UNARMOURED, Proficiency.TRAINED,
                        ArmourCategory.LIGHT, Proficiency.TRAINED
                );
                case "Cleric" -> Map.of(
                        ArmourCategory.UNARMOURED, Proficiency.TRAINED,
                        ArmourCategory.LIGHT, Proficiency.TRAINED,
                        ArmourCategory.MEDIUM, Proficiency.TRAINED
                );
                default -> Map.of();
            };
            if (!proficiencies.isEmpty()) {
                characterClass.setArmourProficiencies(proficiencies);
                classes.save(characterClass);
            }
        });
    }
}
