package com.allan.rpg_manager.domains.characterDomain;
import java.util.*;


import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.services.AttributeRules;
import com.allan.rpg_manager.domains.characterDomain.services.SkillService;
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
    private List<InventoryItem> inventory = new ArrayList<>();
    private int buseHandeds;
    private CharacterClass characterClass;
    private Attribute keyAttribute;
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
            Attribute keyAttribute,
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
        this.keyAttribute = keyAttribute;
        this.ancestry = ancestry;
        this.characterClass = characterClass;
        this.bibliography = bibliography;
    }

    public void completeCreation(AttributeRules attributeRules, SkillService skillService, List<SkillType> skillsExtra,List<Attribute> ancestryFreeBoosts){
        this.attributes = attributeRules.calculateAttributes(this, ancestryFreeBoosts);
        this.maxHealth = attributeRules.calculateMaxHealthPoints(this);
        this.currentHealth = maxHealth;
        int extraSkillsAvailable = skillService.calculateExtraSkillsAvailable(characterClass,attributes);
        skillService.applyClassSkills(skills, skillsExtra,extraSkillsAvailable);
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

    public int bulkCapacity() {
        int strenght = getAttributes().get(Attribute.STRENGTH);
        int strengthModifier = new AttributeRules().calculateModifier(strenght);
        return Math.max(1, 10 + strengthModifier);
    }

    public double carriedBulk() {
        return inventory.stream().mapToDouble(item -> item instanceof Armour ? item.getVolum() : item.getBulk()).sum();
    }

    public boolean encumbered() {
        int strenght = getAttributes().get(Attribute.STRENGTH);
        int strengthModifier = new AttributeRules().calculateModifier(strenght);
        return carriedBulk() > Math.max(1, 5 + strengthModifier);
    }

    public void addItem(InventoryItem item) {
        Objects.requireNonNull(item, "Item is required");
        if (item.getName() == null || item.getName().isBlank() || !Double.isFinite(item.getBulk()) || item.getBulk() < 0)
            throw new IllegalArgumentException("Item name and a non-negative Bulk are required");
        if (carriedBulk() + item.getBulk() > bulkCapacity())
            throw new IllegalArgumentException("Carrying capacity exceeded");
        inventory.add(item);
    }

    public void removeInventoryItem(UUID inventoryItemId) {
        InventoryItem item = inventory.stream().filter(candidate -> Objects.equals(candidate.getId(), inventoryItemId))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Item not found in inventory"));
        inventory.remove(item);
        if (armourEquiped != null && Objects.equals(armourEquiped.getId(), inventoryItemId)) armourEquiped = null;
    }

}
