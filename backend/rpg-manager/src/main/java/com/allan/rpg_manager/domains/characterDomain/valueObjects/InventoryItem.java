package com.allan.rpg_manager.domains.characterDomain.valueObjects;

import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor
public class InventoryItem {
    private UUID id = UUID.randomUUID();
    private String name;
    /** Pathfinder Bulk units; light items can be represented as 0.1 Bulk. */
    private double bulk;
    private String description;
    private int quantity;
    private int volum;
    private boolean equipped;

    public InventoryItem(String name, double bulk) {
        this.name = name;
        this.bulk = bulk;
        this.quantity = 1;
    }
}
