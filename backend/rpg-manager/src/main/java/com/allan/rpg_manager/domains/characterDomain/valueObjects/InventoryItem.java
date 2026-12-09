package com.allan.rpg_manager.domains.characterDomain.valueObjects;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class InventoryItem {
    private String name;
    /** Pathfinder Bulk units; light items can be represented as 0.1 Bulk. */
    private double bulk;
}
