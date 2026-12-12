package com.allan.rpg_manager.domains.characterDomain.valueObjects;

import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Armour extends InventoryItem{

    private Long catalogId;
    private Money priceGold;
    private ArmourCategory category;
    private int bonusCA;
    private int maxDexBonus;
    private int strenghtNeeded;
    private int speedDebuffer;
    private int testDebuffer;
    private Trait trait;
    private Group group;
    public enum Trait {
        BASTION,
        LOUD,
        SIGNS,
    }
    public enum Group{
        FABRIC,
        LEATHER,
        METAL,
        COMPOSED,
        MESH,
        SIGNS
    }
}
