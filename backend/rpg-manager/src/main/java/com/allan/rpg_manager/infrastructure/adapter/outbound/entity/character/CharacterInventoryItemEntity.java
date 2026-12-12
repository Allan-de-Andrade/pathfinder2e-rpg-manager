package com.allan.rpg_manager.infrastructure.adapter.outbound.entity.character;

import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "character_inventory_items")
@Getter
@Setter
public class CharacterInventoryItemEntity {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "character_id", nullable = false)
    private CharacterEntity character;

    @Column(nullable = false)
    private String name;
    private double bulk;
    private String description;
    private int quantity;
    private int volum;
    private Long armourCatalogId;
    @Enumerated(EnumType.STRING)
    private com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory category;
    private int bonusCA;
    private int maxDexBonus;
    private int strengthNeeded;
    private int speedDebuffer;
    private int testDebuffer;
    @Enumerated(EnumType.STRING)
    private Armour.Trait trait;
    @Enumerated(EnumType.STRING)
    @Column(name = "armour_group")
    private Armour.Group armourGroup;
    private int priceValue;
    @Enumerated(EnumType.STRING)
    private com.allan.rpg_manager.domains.characterDomain.Money.MoneyCategory priceCategory;
    @Column(nullable = false)
    private boolean equipped;
    @Column(nullable = false)
    private boolean armour;
}
