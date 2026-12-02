package com.allan.rpg_manager.infrastructure.adapter.outbound.persistence;

import com.allan.rpg_manager.domains.characterDomain.enums.*;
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
                                            AncestryRepositoryJPA ancestries) {
        return args -> {
            if (talents.count() == 0) {
                talents.saveAll(List.of(
                        talent("Ataque Poderoso", "Você desfere um golpe especialmente poderoso; faça um Strike corpo a corpo que causa um dado adicional de dano da arma.", 1),
                        talent("Ataque com Duas Armas", "Faça dois Strikes, um com cada arma corpo a corpo; aplique as penalidades de ataque múltiplo normalmente.", 1),
                        talent("Curandeiro de Combate", "Você pode usar Medicina para tratar ferimentos em combate, com o tempo de atividade reduzido.", 1)
                ));
            }
            if (classes.count() == 0) {
                classes.saveAll(List.of(
                        characterClass("Guerreiro", "Especialista em armas e combate. Perícias treinadas iniciais incluem Atletismo; escolha outras conforme as regras da classe.", 10, Attribute.STRENGTH, List.of(Attribute.STRENGTH, Attribute.DEXTERITY), false, Map.of(SkillType.ATHLETICS, Proficiency.TRAINED), 3),
                        characterClass("Ladino", "Especialista versátil em perícias e ataques precisos. Perícias treinadas iniciais incluem Furtividade ou Ladroagem; escolha outras conforme as regras da classe.", 8, Attribute.DEXTERITY, List.of(Attribute.DEXTERITY), true, Map.of(SkillType.STEALTH, Proficiency.TRAINED), 4),
                        characterClass("Clérigo", "Conjurador divino devotado a uma divindade. Religião é uma perícia treinada de classe.", 8, Attribute.WISDOM, List.of(Attribute.WISDOM), false, Map.of(SkillType.RELIGION, Proficiency.TRAINED), 2)
                ));
            }
            syncPrimaryAttributeChoices(classes);
            if (bibliographies.count() == 0) {
                bibliographies.saveAll(List.of(
                        bibliography("Acólito", "Você serviu em um templo e estudou uma tradição religiosa.", SkillType.RELIGION, Attribute.INTELLIGENCE, Attribute.WISDOM),
                        bibliography("Artesão", "Você aprendeu um ofício e sabe avaliar materiais e trabalho manual.", SkillType.CRAFTING, Attribute.STRENGTH, Attribute.INTELLIGENCE),
                        bibliography("Criminoso", "Você viveu do submundo e aprendeu a agir sem ser percebido.", SkillType.STEALTH, Attribute.DEXTERITY, Attribute.INTELLIGENCE)
                ));
            }
            if (ancestries.count() == 0) {
                ancestries.saveAll(List.of(
                        ancestry("Humano", AncestrySize.MEDIUM, 25, 8, List.of(Language.TADALANO), List.of(Language.ANÃO, Language.ELFICO, Language.GNOMO, Language.HALFLING, Language.ORC), List.of(), 2, null),
                        ancestry("Anão", AncestrySize.MEDIUM, 20, 10, List.of(Language.TADALANO, Language.ANÃO), List.of(Language.GNOMO, Language.ORC, Language.KELISH), List.of(Attribute.CONSTITUTION, Attribute.WISDOM), 1, Attribute.CHARISMA),
                        ancestry("Elfo", AncestrySize.MEDIUM, 30, 6, List.of(Language.TADALANO, Language.ELFICO), List.of(Language.GNOMO, Language.ORC, Language.DRACONICO), List.of(Attribute.DEXTERITY, Attribute.INTELLIGENCE), 1, Attribute.CONSTITUTION),
                        ancestry("Orc", AncestrySize.MEDIUM, 25, 10, List.of(Language.TADALANO, Language.ORC), List.of(Language.ANÃO, Language.ELFICO, Language.GNOMO, Language.HALFLING), List.of(), 2, null)
                ));
            }
            syncFlexibleBoostExamples(ancestries);
        };
    }

    private static TalentEntity talent(String name, String description, int level) {
        TalentEntity e = new TalentEntity(); e.setName(name); e.setDescription(description); e.setLevelRequired(level); return e;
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
        current.stream().filter(item -> "Humano".equalsIgnoreCase(item.getName())).findFirst().ifPresent(human -> {
            human.setAttributesBonus(List.of());
            human.setAttributeFreeBoosts(2);
            ancestries.save(human);
        });
        current.stream().filter(item -> "Anão".equalsIgnoreCase(item.getName())).findFirst().ifPresent(dwarf -> {
            dwarf.setAttributeFreeBoosts(1);
            ancestries.save(dwarf);
        });
        current.stream().filter(item -> "Elfo".equalsIgnoreCase(item.getName())).findFirst().ifPresent(elf -> {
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
                case "Guerreiro" -> {
                    characterClass.setPrimaryAttribute(Attribute.STRENGTH);
                    characterClass.setPrimaryAttributeOptions(List.of(Attribute.STRENGTH, Attribute.DEXTERITY));
                    characterClass.setFreePrimaryAttribute(false);
                }
                case "Ladino" -> {
                    characterClass.setPrimaryAttribute(Attribute.DEXTERITY);
                    characterClass.setPrimaryAttributeOptions(List.of(Attribute.DEXTERITY));
                    characterClass.setFreePrimaryAttribute(true);
                }
                case "Clérigo" -> {
                    characterClass.setPrimaryAttribute(Attribute.WISDOM);
                    characterClass.setPrimaryAttributeOptions(List.of(Attribute.WISDOM));
                    characterClass.setFreePrimaryAttribute(false);
                }
                default -> { }
            }
            if (List.of("Guerreiro", "Ladino", "Clérigo").contains(characterClass.getName())) {
                classes.save(characterClass);
            }
        });
    }
}
