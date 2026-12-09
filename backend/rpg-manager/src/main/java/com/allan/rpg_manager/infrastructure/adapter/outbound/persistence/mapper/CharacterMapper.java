package com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.mapper;

import com.allan.rpg_manager.application.dtos.character.CharacterResponse;
import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.services.AttributeRules;
import com.allan.rpg_manager.domains.characterDomain.services.ArmourRules;
import com.allan.rpg_manager.infrastructure.adapter.outbound.entity.character.CharacterEntity;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

@Component
public class CharacterMapper {
    private final AncestryMapper ancestryMapper;
    private final BibliographyMapper bibliographyMapper;
    private  final ClassMapper classMapper;
    private final SkillMapper skillMapper;
    private final AttributeRules attributeRules;
    private final ArmourRules armourRules;

    public CharacterMapper(AncestryMapper ancestryMapper, BibliographyMapper bibliographyMapper, ClassMapper classMapper, SkillMapper skillMapper, AttributeRules attributeRules, ArmourRules armourRules) {
        this.ancestryMapper = ancestryMapper;
        this.bibliographyMapper = bibliographyMapper;
        this.classMapper = classMapper;
        this.skillMapper = skillMapper;
        this.attributeRules = attributeRules;
        this.armourRules = armourRules;
    }

    public CharacterEntity toEntity(Character character){
        if (character == null) {
            throw new IllegalArgumentException("character can't be null");
        }

        CharacterEntity entity = new CharacterEntity();
        entity.setName(character.getName());
        entity.setBackstory(character.getBackstory());
        entity.setLevel(character.getLevel());
        entity.setCurrentHealth(character.getCurrentHealth());

        entity.setMaxHealth(character.getMaxHealth());
        entity.setAttributes(character.getAttributes());

        entity.setClassEntity(classMapper.toEntity(character.getCharacterClass()));
        entity.setPrimaryAttribute(character.getPrimaryAttribute() == null
                ? character.getCharacterClass().primaryAttribute()
                : character.getPrimaryAttribute());
        entity.setAncestry(ancestryMapper.toEntity(character.getAncestry()));
        entity.setBibliography(bibliographyMapper.toEntity(character.getBibliography()));

        entity.setTalents(Collections.emptyList());
        entity.setSkills(skillMapper.toEntitySkills(character.getSkills()));
        entity.setArmourEquiped(character.getArmourEquiped());
        entity.setArmourInventory(character.getArmourInventory());
        entity.setMoneyValue(character.getMoney().getValue());
        entity.setMoneyCategory(character.getMoney().getCategory());
        entity.setItemsInventory(character.getItemsInventory());
        return entity;
    }

    public Character toDomain(CharacterEntity entity){
        if (entity == null) {
            return null;
        }

        Character domain = new Character();

        domain.setId(entity.getId());
        domain.setName(entity.getName());
        domain.setBackstory(entity.getBackstory());
        domain.setLevel(entity.getLevel());

        domain.setAttributes(entity.getAttributes());
        domain.setMaxHealth(entity.getMaxHealth());
        domain.setCurrentHealth(entity.getCurrentHealth());

        domain.setAncestry(ancestryMapper.toDomain(entity.getAncestry()));
        domain.setBibliography(bibliographyMapper.toDomain(entity.getBibliography()));
        domain.setCharacterClass(classMapper.toDomain(entity.getClassEntity()));
        domain.setPrimaryAttribute(entity.getPrimaryAttribute() == null
                ? domain.getCharacterClass().primaryAttribute()
                : entity.getPrimaryAttribute());

        domain.setTalents(Collections.emptyList());
        domain.setSkills(skillMapper.toDomainSkills(entity.getSkills()));
        domain.setArmourEquiped(entity.getArmourEquiped());
        domain.setArmourInventory(entity.getArmourInventory() == null ? new java.util.ArrayList<>() : entity.getArmourInventory());
        armourRules.synchronizeArmourIdentities(domain);
        domain.setItemsInventory(entity.getItemsInventory() == null ? new java.util.ArrayList<>() : entity.getItemsInventory());
        if (entity.getMoneyCategory() != null && entity.getMoneyValue() != null) {
            domain.setMoney(new Money(entity.getMoneyValue(), entity.getMoneyCategory()));
        }
        domain.setOwnerID(entity.getOwner().getId());
        return domain;
    }
    public CharacterResponse domainToResponse(Character domain){
        armourRules.synchronizeArmourIdentities(domain);
        CharacterResponse response = new CharacterResponse();

        response.setId(domain.getId());
        response.setName(domain.getName());
        response.setBackstory(domain.getBackstory());
        response.setLevel(domain.getLevel());
        ArmourRules.ArmorClassBreakdown armorClass = armourRules.armorClassBreakdown(domain, 0, 0);
        response.setArmorClass(armorClass.total());
        response.setArmorClassBreakdown(new CharacterResponse.ArmorClassBreakdown(
                armorClass.base(), armorClass.dexterity(), armorClass.proficiency(), armorClass.armor(),
                armorClass.otherBonuses(), armorClass.penalties(), armorClass.total()));
        response.setAttributes(domain.getAttributes());
        Map<Attribute, Integer> modifiers = new EnumMap<>(Attribute.class);
        domain.getAttributes().forEach((attribute, score) -> modifiers.put(attribute, attributeRules.calculateModifier(score)));
        response.setModifiers(modifiers);

        response.setMaxHealth(domain.getMaxHealth());
        response.setCurrentHealth(domain.getCurrentHealth());
        response.setMoneyValue(domain.getMoney().getValue());
        response.setMoneyCategory(domain.getMoney().getCategory());
        long copperPieces = domain.getMoney().toCopperPieces();
        response.setGoldBalance(java.math.BigDecimal.valueOf(copperPieces, 2).stripTrailingZeros());
        response.setSilverBalance(java.math.BigDecimal.valueOf(copperPieces, 1).stripTrailingZeros());
        response.setCopperBalance(java.math.BigDecimal.valueOf(copperPieces));
        response.setArmourInventory(domain.getArmourInventory());
        response.setArmourEquiped(domain.getArmourEquiped());
        response.setCarriedBulk(domain.carriedBulk());
        response.setBulkCapacity(domain.bulkCapacity());
        response.setEncumbered(domain.encumbered());
        response.setItemsInventory(domain.getItemsInventory());

        response.setAncestryName(domain.getAncestry().name());
        response.setAncestryId(domain.getAncestry().id());

        response.setClassName(domain.getCharacterClass().name());
        response.setClassId(domain.getCharacterClass().id());
        response.setPrimaryAttribute(domain.getPrimaryAttribute() == null
                ? domain.getCharacterClass().primaryAttribute()
                : domain.getPrimaryAttribute());

        response.setBibliographyName(domain.getBibliography().name());
        response.setBibliographyId(domain.getBibliography().id());

        response.setTalents(Collections.emptyList());
        response.setSkills(domain.getSkills().entrySet().stream().collect(java.util.stream.Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    var skill = entry.getValue();
                    Attribute baseAttribute = skill.getType().getAttribute();
                    int attributeModifier = modifiers.getOrDefault(baseAttribute, 0);
                    return new com.allan.rpg_manager.application.dtos.character.SkillResponse(
                            skill.getType(), skill.getProficiency(), baseAttribute,
                            attributeModifier, skill.calculateValue(attributeModifier, domain.getLevel())
                    );
                },
                (first, ignored) -> first,
                () -> new EnumMap<>(SkillType.class)
        )));
        response.setExtraSkillsAvailable(attributeRules.calculateExtraSkillsAvailable(
                domain.getCharacterClass(), domain.getAttributes()
        ));
        return response;
    }
}
