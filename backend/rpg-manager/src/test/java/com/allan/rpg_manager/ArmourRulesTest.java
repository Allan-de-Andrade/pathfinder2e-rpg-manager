package com.allan.rpg_manager;

import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;
import com.allan.rpg_manager.domains.characterDomain.services.ArmourRules;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.CharacterClass;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.InventoryItem;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArmourRulesTest {
    private final ArmourRules armourRules = new ArmourRules();

    @Test
    void unarmouredDefenceUsesDexterityProficiencyAndSituationalModifiers() {
        Character character = characterWithDexterity(18, 3,
                Map.of(ArmourCategory.UNARMOURED, Proficiency.TRAINED));

        ArmourRules.ArmorClassBreakdown breakdown = armourRules.armorClassBreakdown(character, 2, -1);

        assertEquals(10, breakdown.base());
        assertEquals(4, breakdown.dexterity());
        assertEquals(5, breakdown.proficiency());
        assertEquals(0, breakdown.armor());
        assertEquals(2, breakdown.otherBonuses());
        assertEquals(-1, breakdown.penalties());
        assertEquals(20, breakdown.total());
    }

    @Test
    void wornArmourCapsDexterityAndAddsArmourAndCategoryProficiency() {
        Character character = characterWithDexterity(18, 5,
                Map.of(ArmourCategory.MEDIUM, Proficiency.EXPERT));
        Armour armour = armour(ArmourCategory.MEDIUM, 3, 1, 14, 2);
        character.setArmourEquiped(armour);

        ArmourRules.ArmorClassBreakdown breakdown = armourRules.armorClassBreakdown(character, 0, 0);

        assertEquals(1, breakdown.dexterity());
        assertEquals(9, breakdown.proficiency());
        assertEquals(3, breakdown.armor());
        assertEquals(23, breakdown.total());
    }

    @Test
    void untrainedArmourProficiencyDoesNotAddCharacterLevel() {
        Character character = characterWithDexterity(14, 7,
                Map.of(ArmourCategory.UNARMOURED, Proficiency.UNTRAINED));

        assertEquals(12, armourRules.armorClassBreakdown(character, 0, 0).total());
    }

    @Test
    void armourOffersExposePurchaseRestrictions() {
        Character character = characterWithDexterity(10, 1, Map.of());
        character.getAttributes().put(Attribute.STRENGTH, 10);
        character.setMoney(new Money(0, Money.MoneyCategory.COPPER));

        List<ArmourRules.ArmourOfferAvailability> offers = armourRules.availableArmour(character);
        ArmourRules.ArmourOfferAvailability fullPlate = offers.stream()
                .filter(offer -> offer.id().equals("full-plate"))
                .findFirst().orElseThrow();

        assertEquals(9, offers.size());
        assertFalse(fullPlate.canPurchase());
        assertNotNull(fullPlate.purchaseRestriction());
        assertTrue(fullPlate.purchaseRestriction().contains("Strength 18"));
        assertEquals(9, armourRules.availableArmour().size());
    }

    @Test
    void buyingArmourAddsItToInventoryAndDeductsItsPrice() {
        Character character = characterWithDexterity(12, 1, Map.of());
        character.getAttributes().put(Attribute.STRENGTH, 10);

        armourRules.buyArmour(character, "padded");

        assertEquals(1, character.getArmourInventory().size());
        assertEquals("Padded Armor", character.getArmourInventory().get(0).getName());
        assertEquals(1, character.getArmourInventory().get(0).getVolum());
        assertEquals(1480, character.getMoney().toCopperPieces());
        assertEquals(Money.MoneyCategory.COPPER, character.getMoney().getCategory());
    }

    @Test
    void buyingArmourRejectsUnknownOffersLowStrengthInsufficientBulkAndFunds() {
        Character character = characterWithDexterity(10, 1, Map.of());
        character.getAttributes().put(Attribute.STRENGTH, 10);

        assertThrows(IllegalArgumentException.class, () -> armourRules.buyArmour(character, "unknown"));
        assertThrows(IllegalArgumentException.class, () -> armourRules.buyArmour(character, "full-plate"));

        character.setItemsInventory(List.of(new InventoryItem("Heavy crate", 10)));
        assertThrows(IllegalArgumentException.class, () -> armourRules.buyArmour(character, "padded"));

        character.setItemsInventory(List.of());
        character.setMoney(new Money(0, Money.MoneyCategory.COPPER));
        assertThrows(IllegalArgumentException.class, () -> armourRules.buyArmour(character, "padded"));
    }

    @Test
    void equipUnequipAndRemoveArmourKeepEquippedStateConsistent() {
        Character character = characterWithDexterity(12, 1, Map.of());
        character.getAttributes().put(Attribute.STRENGTH, 10);
        armourRules.buyArmour(character, "padded");
        Armour bought = character.getArmourInventory().get(0);

        armourRules.equipArmour(character, 0);
        assertEquals(bought, character.getArmourEquiped());

        armourRules.unequipArmour(character);
        assertNull(character.getArmourEquiped());

        armourRules.equipArmour(character, 0);
        armourRules.removeArmour(character, 0);
        assertTrue(character.getArmourInventory().isEmpty());
        assertNull(character.getArmourEquiped());
    }

    @Test
    void equipmentOperationsRejectInvalidInventoryIndexes() {
        Character character = characterWithDexterity(12, 1, Map.of());

        assertThrows(IllegalArgumentException.class, () -> armourRules.equipArmour(character, -1));
        assertThrows(IllegalArgumentException.class, () -> armourRules.removeArmour(character, 0));
    }

    @Test
    void synchronizingArmourIdsLinksEquivalentEquippedAndInventoryItems() {
        Character character = characterWithDexterity(12, 1, Map.of());
        Armour inInventory = armour(ArmourCategory.LIGHT, 1, 3, 10, 1);
        Armour equippedCopy = armour(ArmourCategory.LIGHT, 1, 3, 10, 1);
        inInventory.setId(null);
        equippedCopy.setId(null);
        character.setArmourInventory(List.of(inInventory));
        character.setArmourEquiped(equippedCopy);

        armourRules.synchronizeArmourIdentities(character);

        assertNotNull(inInventory.getId());
        assertEquals(inInventory.getId(), equippedCopy.getId());
    }

    @Test
    void armourClassRequiresClassAndDexterity() {
        Character character = new Character();
        character.setAttributes(Map.of(Attribute.DEXTERITY, 12));

        assertThrows(IllegalStateException.class, () -> armourRules.armorClassBreakdown(character, 0, 0));

        Character missingDexterity = characterWithDexterity(12, 1, Map.of());
        missingDexterity.setAttributes(Map.of(Attribute.STRENGTH, 10));
        assertThrows(IllegalStateException.class, () -> armourRules.armorClassBreakdown(missingDexterity, 0, 0));
    }

    @Test
    void buyingArmourRequiresStrengthToBePresent() {
        Character character = characterWithDexterity(12, 1, Map.of());
        character.setAttributes(Map.of(Attribute.DEXTERITY, 12));

        assertThrows(IllegalStateException.class, () -> armourRules.buyArmour(character, "padded"));
    }

    private Character characterWithDexterity(int dexterity, int level,
                                               Map<ArmourCategory, Proficiency> proficiencies) {
        Character character = new Character();
        character.setLevel(level);
        EnumMap<Attribute, Integer> attributes = new EnumMap<>(Attribute.class);
        for (Attribute attribute : Attribute.values()) attributes.put(attribute, 10);
        attributes.put(Attribute.DEXTERITY, dexterity);
        attributes.put(Attribute.STRENGTH, 18);
        character.setAttributes(attributes);
        character.setCharacterClass(new CharacterClass(1L, "Test class", "", List.of(), 8,
                List.of(), false, List.of(), 0, Map.of(
                        ArmourCategory.UNARMOURED, proficiencies.getOrDefault(ArmourCategory.UNARMOURED, Proficiency.UNTRAINED),
                        ArmourCategory.LIGHT, proficiencies.getOrDefault(ArmourCategory.LIGHT, Proficiency.UNTRAINED),
                        ArmourCategory.MEDIUM, proficiencies.getOrDefault(ArmourCategory.MEDIUM, Proficiency.UNTRAINED),
                        ArmourCategory.HEAVY, proficiencies.getOrDefault(ArmourCategory.HEAVY, Proficiency.UNTRAINED)
                )));
        return character;
    }

    private Armour armour(ArmourCategory category, int bonus, int maxDexBonus, int strengthRequired, int bulk) {
        Armour armour = new Armour();
        armour.setName("Test armour");
        armour.setCategory(category);
        armour.setBonusCA(bonus);
        armour.setMaxDexBonus(maxDexBonus);
        armour.setStrenghtNeeded(strengthRequired);
        armour.setVolum(bulk);
        return armour;
    }
}
