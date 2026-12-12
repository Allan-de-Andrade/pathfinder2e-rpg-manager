package com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.mapper;

import com.allan.rpg_manager.application.dtos.character.CharacterResponse;
import com.allan.rpg_manager.application.dtos.character.SkillResponse;
import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.InventoryItem;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.services.AttributeRules;
import com.allan.rpg_manager.domains.characterDomain.services.ArmourRules;
import com.allan.rpg_manager.domains.characterDomain.services.SkillService;
import com.allan.rpg_manager.infrastructure.adapter.outbound.entity.character.CharacterEntity;
import com.allan.rpg_manager.infrastructure.adapter.outbound.entity.character.CharacterInventoryItemEntity;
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
    private final SkillService skillService;

    public CharacterMapper(AncestryMapper ancestryMapper, BibliographyMapper bibliographyMapper, ClassMapper classMapper, SkillMapper skillMapper, AttributeRules attributeRules, ArmourRules armourRules, SkillService skillService) {
        this.ancestryMapper = ancestryMapper;
        this.bibliographyMapper = bibliographyMapper;
        this.classMapper = classMapper;
        this.skillMapper = skillMapper;
        this.attributeRules = attributeRules;
        this.armourRules = armourRules;
        this.skillService = skillService;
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
        entity.setPrimaryAttribute(character.getKeyAttribute() == null
                ? character.getCharacterClass().allowedPrimaryAttributes().stream().findFirst().orElse(null)
                : character.getKeyAttribute());
        entity.setAncestry(ancestryMapper.toEntity(character.getAncestry()));
        entity.setBibliography(bibliographyMapper.toEntity(character.getBibliography()));

        entity.setTalents(Collections.emptyList());
        entity.setSkills(skillMapper.toEntitySkills(character.getSkills()));
        armourRules.synchronizeArmourIdentities(character);
        entity.setInventoryItems(character.getInventory().stream().map(item -> toInventoryEntity(item, entity))
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new)));
        entity.setMoneyValue(character.getMoney().getValue());
        entity.setMoneyCategory(character.getMoney().getCategory());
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
        domain.setKeyAttribute(entity.getPrimaryAttribute() == null
                ? domain.getCharacterClass().allowedPrimaryAttributes().stream().findFirst().orElse(null)
                : entity.getPrimaryAttribute());

        domain.setTalents(Collections.emptyList());
        domain.setSkills(skillMapper.toDomainSkills(entity.getSkills()));
        java.util.List<InventoryItem> inventory = entity.getInventoryItems() == null ? new java.util.ArrayList<>()
                : entity.getInventoryItems().stream().map(this::toInventoryDomain)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
        domain.setInventory(inventory);
        domain.setArmourEquiped(inventory.stream().filter(Armour.class::isInstance).map(Armour.class::cast)
                .filter(InventoryItem::isEquipped).findFirst().orElse(null));
        armourRules.synchronizeArmourIdentities(domain);
        if (entity.getMoneyCategory() != null && entity.getMoneyValue() != null) {
            domain.setMoney(new Money(entity.getMoneyValue(), entity.getMoneyCategory()));
        }
        domain.setOwnerID(entity.getOwner().getId());
        return domain;
    }

    private CharacterInventoryItemEntity toInventoryEntity(InventoryItem item, CharacterEntity character) {
        CharacterInventoryItemEntity entity = new CharacterInventoryItemEntity();
        entity.setId(item.getId());
        entity.setCharacter(character);
        entity.setName(item.getName());
        entity.setBulk(item.getBulk());
        entity.setDescription(item.getDescription());
        entity.setQuantity(item.getQuantity());
        entity.setVolum(item.getVolum());
        entity.setEquipped(item.isEquipped());
        if (item instanceof Armour armour) {
            entity.setArmour(true);
            entity.setArmourCatalogId(armour.getCatalogId());
            entity.setCategory(armour.getCategory());
            entity.setBonusCA(armour.getBonusCA());
            entity.setMaxDexBonus(armour.getMaxDexBonus());
            entity.setStrengthNeeded(armour.getStrenghtNeeded());
            entity.setSpeedDebuffer(armour.getSpeedDebuffer());
            entity.setTestDebuffer(armour.getTestDebuffer());
            entity.setTrait(armour.getTrait());
            entity.setArmourGroup(armour.getGroup());
            if (armour.getPriceGold() != null) {
                entity.setPriceValue(armour.getPriceGold().getValue());
                entity.setPriceCategory(armour.getPriceGold().getCategory());
            }
        }
        return entity;
    }

    private InventoryItem toInventoryDomain(CharacterInventoryItemEntity entity) {
        InventoryItem item = entity.isArmour() ? new Armour() : new InventoryItem();
        item.setId(entity.getId());
        item.setName(entity.getName());
        item.setBulk(entity.getBulk());
        item.setDescription(entity.getDescription());
        item.setQuantity(entity.getQuantity());
        item.setVolum(entity.getVolum());
        item.setEquipped(entity.isEquipped());
        if (item instanceof Armour armour) {
            armour.setCatalogId(entity.getArmourCatalogId());
            armour.setCategory(entity.getCategory());
            armour.setBonusCA(entity.getBonusCA());
            armour.setMaxDexBonus(entity.getMaxDexBonus());
            armour.setStrenghtNeeded(entity.getStrengthNeeded());
            armour.setSpeedDebuffer(entity.getSpeedDebuffer());
            armour.setTestDebuffer(entity.getTestDebuffer());
            armour.setTrait(entity.getTrait());
            armour.setGroup(entity.getArmourGroup());
            if (entity.getPriceCategory() != null)
            armour.setPriceGold(new Money(entity.getPriceValue(), entity.getPriceCategory()));
        }
        return item;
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
        response.setInventory(domain.getInventory());
        response.setArmourEquiped(domain.getArmourEquiped());
        response.setCarriedBulk(domain.carriedBulk());
        response.setBulkCapacity(domain.bulkCapacity());
        response.setEncumbered(domain.encumbered());

        response.setAncestryName(domain.getAncestry().name());
        response.setAncestryId(domain.getAncestry().id());

        response.setClassName(domain.getCharacterClass().name());
        response.setClassId(domain.getCharacterClass().id());
        response.setPrimaryAttribute(domain.getKeyAttribute() == null
                ? domain.getCharacterClass().allowedPrimaryAttributes().stream().findFirst().orElse(null)
                : domain.getKeyAttribute());

        response.setBibliographyName(domain.getBibliography().name());
        response.setBibliographyId(domain.getBibliography().id());

        response.setTalents(Collections.emptyList());
        Map<SkillType, SkillResponse> skillResponses = new EnumMap<>(SkillType.class);
        skillService.calculateCharacterSkills(domain).forEach((type, value) -> skillResponses.put(type,
                new SkillResponse(value.type(), value.proficiency(), value.baseAttribute(),
                        value.attributeModifier(), value.value())));
        response.setSkills(skillResponses);
        response.setExtraSkillsAvailable(skillService.calculateExtraSkillsAvailable(
                domain.getCharacterClass(), domain.getAttributes()
        ));
        return response;
    }
}
