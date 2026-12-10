package com.allan.rpg_manager.domains.characterDomain.services;

import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class ArmourRules {

    public record ArmourOffer(String id, String name, int price, Money.MoneyCategory denomination,
                              ArmourCategory category, int bonusCA, int maxDexBonus,
                              int strengthRequired, int speedPenalty, int bulk) {}

    public record ArmourOfferAvailability(String id, String name, int price, Money.MoneyCategory denomination,
                                          ArmourCategory category, int bonusCA, int maxDexBonus,
                                          int strengthRequired, int speedPenalty, int bulk,
                                          boolean canPurchase, String purchaseRestriction) {}

    public record ArmorClassBreakdown(int base, int dexterity, int proficiency, int armor,
                                      int otherBonuses, int penalties) {
        public int total() { return base + dexterity + proficiency + armor + otherBonuses + penalties; }
    }

    private static final List<ArmourOffer> ARMOUR_OFFERS = List.of(
            new ArmourOffer("padded", "Padded Armor", 2, Money.MoneyCategory.SILVER, ArmourCategory.LIGHT, 1, 3, 10, 0, 1),
            new ArmourOffer("leather", "Leather Armor", 2, Money.MoneyCategory.GOLD, ArmourCategory.LIGHT, 1, 4, 10, 0, 1),
            new ArmourOffer("studded-leather", "Studded Leather", 3, Money.MoneyCategory.GOLD, ArmourCategory.LIGHT, 2, 3, 12, 0, 1),
            new ArmourOffer("chain-shirt", "Chain Shirt", 5, Money.MoneyCategory.GOLD, ArmourCategory.LIGHT, 2, 3, 12, 0, 1),
            new ArmourOffer("hide", "Hide Armor", 2, Money.MoneyCategory.GOLD, ArmourCategory.MEDIUM, 3, 2, 14, -5, 2),
            new ArmourOffer("chain-mail", "Chain Mail", 6, Money.MoneyCategory.GOLD, ArmourCategory.MEDIUM, 4, 1, 14, -5, 2),
            new ArmourOffer("breastplate", "Breastplate", 8, Money.MoneyCategory.GOLD, ArmourCategory.MEDIUM, 4, 1, 14, 0, 2),
            new ArmourOffer("half-plate", "Half Plate", 18, Money.MoneyCategory.GOLD, ArmourCategory.HEAVY, 5, 1, 16, -10, 3),
            new ArmourOffer("full-plate", "Full Plate", 30, Money.MoneyCategory.GOLD, ArmourCategory.HEAVY, 6, 0, 18, -10, 4)
    );

    public List<ArmourOffer> availableArmour() { return ARMOUR_OFFERS; }

    public List<ArmourOfferAvailability> availableArmour(Character character) {
        return ARMOUR_OFFERS.stream().map(offer -> {
            String restriction = purchaseRestriction(character, offer);
            return new ArmourOfferAvailability(offer.id(), offer.name(), offer.price(), offer.denomination(),
                    offer.category(), offer.bonusCA(), offer.maxDexBonus(), offer.strengthRequired(),
                    offer.speedPenalty(), offer.bulk(), restriction == null, restriction);
        }).toList();
    }

    public void buyArmour(Character character, String armourId) {
        ArmourOffer offer = ARMOUR_OFFERS.stream().filter(item -> item.id().equals(armourId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Armour not found"));
        Armour armour = new Armour();
        armour.setName(offer.name());
        armour.setPriceGold(new Money(offer.price(), offer.denomination()));
        armour.setCategory(offer.category());
        armour.setBonusCA(offer.bonusCA());
        armour.setMaxDexBonus(offer.maxDexBonus());
        armour.setStrenghtNeeded(offer.strengthRequired());
        armour.setSpeedDebuffer(offer.speedPenalty());
        armour.setVolum(offer.bulk());
        validatePurchase(character, armour);
        character.setMoney(character.getMoney().subtract(armour.getPriceGold()));
        character.getArmourInventory().add(armour);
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

    private String purchaseRestriction(Character character, ArmourOffer offer) {
        Armour armour = new Armour();
        armour.setName(offer.name());
        armour.setPriceGold(new Money(offer.price(), offer.denomination()));
        armour.setCategory(offer.category());
        armour.setBonusCA(offer.bonusCA());
        armour.setMaxDexBonus(offer.maxDexBonus());
        armour.setStrenghtNeeded(offer.strengthRequired());
        armour.setSpeedDebuffer(offer.speedPenalty());
        armour.setVolum(offer.bulk());
        try {
            validatePurchase(character, armour);
            return null;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            return exception.getMessage();
        }
    }

    public void equipArmour(Character character, int inventoryIndex) {
        Armour armour = getArmour(character, inventoryIndex);
        character.setArmourEquiped(armour);
    }

    public void unequipArmour(Character character) { character.setArmourEquiped(null); }

    public void removeArmour(Character character, int inventoryIndex) {
        Armour removed = getArmour(character, inventoryIndex);
        character.getArmourInventory().remove(inventoryIndex);
        Armour equipped = character.getArmourEquiped();
        if (equipped != null && Objects.equals(equipped.getId(), removed.getId()))
            character.setArmourEquiped(null);
    }

    private Armour getArmour(Character character, int inventoryIndex) {
        List<Armour> inventory = character.getArmourInventory();
        if (inventory == null || inventoryIndex < 0 || inventoryIndex >= inventory.size())
            throw new IllegalArgumentException("Armour not found in inventory");
        return inventory.get(inventoryIndex);
    }

    public void synchronizeArmourIdentities(Character character) {
        List<Armour> inventory = character.getArmourInventory();
        if (inventory == null) {
            inventory = new java.util.ArrayList<>();
            character.setArmourInventory(inventory);
        }
        inventory.forEach(armour -> {
            if (armour.getId() == null) armour.setId(UUID.randomUUID());
        });
        Armour equipped = character.getArmourEquiped();
        if (equipped != null && equipped.getId() == null) {
            Armour matching = inventory.stream().filter(armour -> sameArmourDetails(armour, equipped)).findFirst().orElse(null);
            equipped.setId(matching == null ? UUID.randomUUID() : matching.getId());
        }
    }

    private boolean sameArmourDetails(Armour left, Armour right) {
        return Objects.equals(left.getName(), right.getName()) && left.getCategory() == right.getCategory() &&
                left.getVolum() == right.getVolum() && left.getBonusCA() == right.getBonusCA() &&
                left.getMaxDexBonus() == right.getMaxDexBonus() && left.getStrenghtNeeded() == right.getStrenghtNeeded();
    }

    public ArmorClassBreakdown armorClassBreakdown(Character character, int otherBonuses, int penalties) {
        if (character.getCharacterClass() == null || character.getAttributes() == null || character.getAttributes().get(Attribute.DEXTERITY) == null)
            throw new IllegalStateException("Class and Dexterity are required to calculate Armor Class");
        Armour equipped = character.getArmourEquiped();
        ArmourCategory category = equipped == null || equipped.getCategory() == null ? ArmourCategory.UNARMOURED : equipped.getCategory();
        int dexterityModifier = (int) Math.floor(character.getAttributes().get(Attribute.DEXTERITY) / 2.0 - 5);
        if (equipped != null && equipped.getMaxDexBonus() >= 0)
            dexterityModifier = Math.min(dexterityModifier, equipped.getMaxDexBonus());
        Proficiency proficiency = character.getCharacterClass().armourProficiency(category);
        int proficiencyBonus = proficiency == Proficiency.UNTRAINED ? 0 : character.getLevel() + proficiency.getBonus();
        int armorBonus = equipped == null ? 0 : equipped.getBonusCA();
        return new ArmorClassBreakdown(10, dexterityModifier, proficiencyBonus, armorBonus, otherBonuses, penalties);
    }
}
