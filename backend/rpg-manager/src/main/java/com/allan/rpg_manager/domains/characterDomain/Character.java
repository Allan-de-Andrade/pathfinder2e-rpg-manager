package com.allan.rpg_manager.domains.characterDomain;
import java.util.*;

import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.services.AttributeRules;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Character {
    private Long id;
    private UUID ownerID;
    private String name;
    private String backstory;
    private int maxHealth;
    private int currentHealth;
    private int level;
    private Money money = new Money(150, Money.MoneyCategory.SILVER);
    private Armour armourEquiped;
    private List<Armour> armourInventory = new ArrayList<>();
    private List<InventoryItem> itemsInventory = new ArrayList<>();
    private CharacterClass characterClass;
    private Attribute primaryAttribute;
    private Ancestry ancestry; // character ancestry
    private Bibliography bibliography;  //bibliografia (origem) do personagem
    private Map<Attribute, Integer> attributes;
    private Map<SkillType,Skill> skills = new HashMap<>();
    private List<Talent> talents = new ArrayList<>();
    private Heritage heritage;

    public Character(
            UUID ownerId,
            String name,
            String backstory,
            int level,
            Map<Attribute, Integer> attributes,
            Attribute primaryAttribute,
            Ancestry ancestry,
            CharacterClass characterClass,
            Bibliography bibliography
    ) {
        if (level < 1) {
            throw new IllegalArgumentException("Level must be at least 1");
        }
        this.ownerID = ownerId;
        this.name = name;
        this.backstory = backstory;
        this.level = level;
        this.attributes = attributes;
        this.primaryAttribute = primaryAttribute;
        this.ancestry = ancestry;
        this.characterClass = characterClass;
        this.bibliography = bibliography;
        this.skills = generateDefaultSkills();
        applySkills(characterClass.fixedSkills());
        applySkills(bibliography.skills());
    }
    public void completeCreation(AttributeRules attributeRules,List<SkillType> skillsExtra,List<Attribute> ancestryFreeBoosts){
        this.attributes = attributeRules.calculateAttributes(this, ancestryFreeBoosts);
        this.maxHealth = attributeRules.calculateMaxHealthPoints(this);
        this.currentHealth = maxHealth;
        int quantitySkillsExtra = attributeRules.calculateExtraSkillsAvailable(characterClass, attributes);
        applySkillsExtraClass(skillsExtra, quantitySkillsExtra);
    }

    public Map<SkillType,Skill> generateDefaultSkills(){
        Map<SkillType,Skill> default_skills = new HashMap<>();
        for(SkillType skillType : SkillType.values()){
            default_skills.put(skillType,new Skill(skillType, Proficiency.UNTRAINED));
        }
        return default_skills;
    }

    public void applySkills(List<Skill> sourceSkills){
        for(Skill skill : sourceSkills){
            Skill characterSkill = this.skills.get(skill.getType());
            characterSkill.upgrade(skill.getProficiency());
            this.skills.replace(characterSkill.getType(),characterSkill);
        }
    }

    //function apply extra Skills from class choice by user
    private void applySkillsExtraClass(List<SkillType> extraSkills, int quantitySkillsExtra){
        List<Skill> skills = new ArrayList<>();

        for(SkillType skillType : extraSkills){
            Skill skill = new Skill(skillType,Proficiency.TRAINED);
            skills.add(skill);
        }

        if(extraSkills.size() == quantitySkillsExtra){
            applySkills(skills);
        }
        else
            throw new IllegalArgumentException("extra skills need to be " + quantitySkillsExtra + " skills for be applied");
    }

    public void setCurrentHealth(int health){
        if(health <= maxHealth && health >= 0){
            this.currentHealth = health;
        }
    }
    public void setMaxHealth(int health){
        if(health > 0){
            this.maxHealth = health;
        }
    }
    public void setHeritage(Heritage heritage){
        if(heritage.getAncestryRequired().equals(ancestry))
            this.heritage = heritage;
    }

    public int strengthModifier() {
        Integer strength = attributes == null ? null : attributes.get(Attribute.STRENGTH);
        if (strength == null) throw new IllegalStateException("Strength is required for carrying capacity");
        return (int) Math.floor(strength / 2.0 - 5);
    }

    public int bulkCapacity() { return Math.max(1, 10 + strengthModifier()); }

    public double carriedBulk() {
        return armourInventory.stream().mapToInt(Armour::getVolum).sum()
                + itemsInventory.stream().mapToDouble(InventoryItem::getBulk).sum();
    }

    public boolean encumbered() { return carriedBulk() > Math.max(1, 5 + strengthModifier()); }

    public void addItem(InventoryItem item) {
        Objects.requireNonNull(item, "Item is required");
        if (item.getName() == null || item.getName().isBlank() || !Double.isFinite(item.getBulk()) || item.getBulk() < 0)
            throw new IllegalArgumentException("Item name and a non-negative Bulk are required");
        if (carriedBulk() + item.getBulk() > bulkCapacity())
            throw new IllegalArgumentException("Carrying capacity exceeded");
        itemsInventory.add(item);
    }

    public void removeInventoryItem(int inventoryIndex) {
        if (itemsInventory == null || inventoryIndex < 0 || inventoryIndex >= itemsInventory.size())
            throw new IllegalArgumentException("Item not found in inventory");
        itemsInventory.remove(inventoryIndex);
    }

}
