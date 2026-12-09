package com.allan.rpg_manager.application.dtos.character;

import com.allan.rpg_manager.domains.characterDomain.Talent;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.InventoryItem;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
@Getter
@Setter
public class CharacterResponse {
    private Long id;
    private String name;
    private String backstory;
    private int maxHealth;
    private int currentHealth;
    private int level;
    private int armorClass;
    private ArmorClassBreakdown armorClassBreakdown;
    private String className;
    private String ancestryName;
    private String bibliographyName;
    private String heritageName;
    private Long classId;
    private Attribute primaryAttribute;
    private Long ancestryId;
    private Long bibliographyId;
    private Long heritageId;
    private Map<Attribute, Integer> attributes;
    private Map<Attribute,Integer> modifiers;
    private Map<SkillType, SkillResponse> skills = new EnumMap<>(SkillType.class);
    private int extraSkillsAvailable;
    private List<Talent> talents = new ArrayList<>();
    private int moneyValue;
    private Money.MoneyCategory moneyCategory;
    private BigDecimal copperBalance;
    private BigDecimal silverBalance;
    private BigDecimal goldBalance;
    private List<Armour> armourInventory = new ArrayList<>();
    private Armour armourEquiped;
    private double carriedBulk;
    private int bulkCapacity;
    private boolean encumbered;
    private List<InventoryItem> itemsInventory = new ArrayList<>();

    public record ArmorClassBreakdown(int base, int dexterity, int proficiency, int armor,
                                      int otherBonuses, int penalties, int total) {}
}
