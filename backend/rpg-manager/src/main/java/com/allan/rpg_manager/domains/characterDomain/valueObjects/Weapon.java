package com.allan.rpg_manager.domains.characterDomain.valueObjects;

import com.allan.rpg_manager.domains.characterDomain.Money;

import java.util.List;

public class Weapon extends InventoryItem {
    private Money priceGold;
    private int handsNeed;
    private int damageDice;
    private TypeDamage typeDamage;
    private List<WeaponTraits> traits;
    private int rangeWeapon = 0; // 0 is equal a physical attack
    private int reloadNeed = 0;
    private InventoryItem reloadItem;

    private enum TypeDamage{
        DRILLER,
        CORTUDANTE
    }
    private enum WeaponTraits{

    }
}
