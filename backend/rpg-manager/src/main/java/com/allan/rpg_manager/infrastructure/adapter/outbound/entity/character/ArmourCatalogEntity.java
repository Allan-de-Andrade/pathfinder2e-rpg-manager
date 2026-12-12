package com.allan.rpg_manager.infrastructure.adapter.outbound.entity.character;

import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "armour_catalog")
@Getter @Setter @NoArgsConstructor
public class ArmourCatalogEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String name;
    @Enumerated(EnumType.STRING) private ArmourCategory category;
    @Column(name = "bonus_ca") private int bonusCA;
    private int maxDexBonus;
    private int strengthNeeded;
    private int speedDebuffer;
    private int testDebuffer;
    private int bulk;
    @Enumerated(EnumType.STRING) private Armour.Trait trait;
    @Enumerated(EnumType.STRING) @Column(name = "armour_group") private Armour.Group armourGroup;
    private int price;
    @Enumerated(EnumType.STRING) private Money.MoneyCategory denomination;
}
