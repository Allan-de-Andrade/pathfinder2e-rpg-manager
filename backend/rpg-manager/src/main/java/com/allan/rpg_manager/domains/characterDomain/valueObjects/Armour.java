package com.allan.rpg_manager.domains.characterDomain.valueObjects;

import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class Armour {

    @Column(name = "armour_id")
    private UUID id = UUID.randomUUID();

    @Column(name = "armour_name")
    private String name;

    @Transient
    private Money priceGold;
    @Enumerated(EnumType.STRING)
    private ArmourCategory category;
    private int bonusCA;
    private int maxDexBonus;
    private int strenghtNeeded;
    private int speedDebuffer;
    private int volum;
    private int testDebuffer;
    @Enumerated(EnumType.STRING)
    private Trait trait;
    @Enumerated(EnumType.STRING)
    @Column(name = "armour_group")
    private Group group;

    enum Trait {
        BASTION,
        LOUD,
        SIGNS,
    }
    enum Group{
        FABRIC,
        LEATHER,
        METAL,
        COMPOSED,
        MESH,
        SIGNS
    }

}
