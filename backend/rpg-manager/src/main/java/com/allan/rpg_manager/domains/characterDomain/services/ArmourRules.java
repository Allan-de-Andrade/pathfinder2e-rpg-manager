package com.allan.rpg_manager.domains.characterDomain.services;

import com.allan.rpg_manager.application.port.out.character.ArmourRepository;
import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.InventoryItem;
import org.springframework.stereotype.Service;
import java.util.Objects;
import java.util.UUID;

@Service
public class ArmourRules {
    public record ArmorClassBreakdown(int base, int dexterity, int proficiency, int armor,
                                      int otherBonuses, int penalties) {
        public int total() { return base + dexterity + proficiency + armor + otherBonuses + penalties; }
    }

    public void buyArmour(Character character,Armour armour) {
        validatePurchase(character, armour);
        character.setMoney(character.getMoney().subtract(armour.getPriceGold()));
        character.addItem(armour);
    }

    private void validatePurchase(Character character, Armour armour) {
        Integer strength = character.getAttributes() == null ? null : character.getAttributes().get(Attribute.STRENGTH);
        if (strength == null) throw new IllegalStateException("Strength is required to buy armor.");
        if (strength < armour.getStrenghtNeeded())
            throw new IllegalArgumentException("Your Strength is too low. " + armour.getName() + " requires Strength " + armour.getStrenghtNeeded() + ".");
        if (character.carriedBulk() + armour.getVolum() > character.bulkCapacity())
            throw new IllegalArgumentException("Not enough carrying capacity. This armor requires " + armour.getVolum() + " Bulk, and your maximum is " + character.bulkCapacity() + ".");
        if (character.getMoney().toCopperPieces() < armour.getPriceGold().toCopperPieces())
            throw new IllegalArgumentException("Not enough money. This armor costs " + armour.getPriceGold().getValue() + " " + armour.getPriceGold().getCategory().name().toLowerCase() + " pieces.");
    }

    public void equipArmour(Character character, UUID inventoryItemId) {
        InventoryItem item = findInventoryItem(character, inventoryItemId);
        if (!(item instanceof Armour armour)) throw new IllegalArgumentException("Inventory item is not armor");
        if (character.getArmourEquiped() != null) character.getArmourEquiped().setEquipped(false);
        armour.setEquipped(true);
        character.setArmourEquiped(armour);
    }

    public void unequipArmour(Character character) {
        if (character.getArmourEquiped() != null) character.getArmourEquiped().setEquipped(false);
        character.setArmourEquiped(null);
    }

    public void synchronizeArmourIdentities(Character character) {
        if (character.getInventory() == null) character.setInventory(new java.util.ArrayList<>());
        character.getInventory().forEach(item -> { if (item.getId() == null) item.setId(UUID.randomUUID()); });
        if (character.getArmourEquiped() != null) {
            Armour equipped = character.getArmourEquiped();
            Armour inventoryItem = character.getInventory().stream().filter(Armour.class::isInstance).map(Armour.class::cast)
                    .filter(item -> Objects.equals(item.getId(), equipped.getId())).findFirst().orElse(null);
            if (inventoryItem == null) character.setArmourEquiped(null);
            else character.setArmourEquiped(inventoryItem);
        }
    }

    private InventoryItem findInventoryItem(Character character, UUID id) {
        return character.getInventory().stream().filter(item -> Objects.equals(item.getId(), id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));
    }

    public ArmorClassBreakdown armorClassBreakdown(Character character, int otherBonuses, int penalties) {
        if (character.getCharacterClass() == null || character.getAttributes() == null || character.getAttributes().get(Attribute.DEXTERITY) == null)
            throw new IllegalStateException("Class and Dexterity are required to calculate Armor Class");
        Armour equipped = character.getArmourEquiped();
        ArmourCategory category = equipped == null || equipped.getCategory() == null ? ArmourCategory.UNARMOURED : equipped.getCategory();
        int dexterityModifier = (int) Math.floor(character.getAttributes().get(Attribute.DEXTERITY) / 2.0 - 5);
        if (equipped != null && equipped.getMaxDexBonus() >= 0) dexterityModifier = Math.min(dexterityModifier, equipped.getMaxDexBonus());
        Proficiency proficiency = character.getCharacterClass().armourProficiency(category);
        int proficiencyBonus = proficiency == Proficiency.UNTRAINED ? 0 : character.getLevel() + proficiency.getBonus();
        int armorBonus = equipped == null ? 0 : equipped.getBonusCA();
        return new ArmorClassBreakdown(10, dexterityModifier, proficiencyBonus, armorBonus, otherBonuses, penalties);
    }
}
