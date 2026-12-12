package com.allan.rpg_manager;

import com.allan.rpg_manager.application.port.out.character.ArmourRepository;
import com.allan.rpg_manager.application.port.out.character.CharacterRepository;
import com.allan.rpg_manager.application.services.CharacterService;
import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.CharacterFactory;
import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.Proficiency;
import com.allan.rpg_manager.domains.characterDomain.services.ArmourRules;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.CharacterClass;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.InventoryItem;
import com.allan.rpg_manager.application.port.out.character.CharacterClassRepository;
import com.allan.rpg_manager.application.port.out.character.AncestryRepository;
import com.allan.rpg_manager.application.port.out.character.BibliographyRepository;
import com.allan.rpg_manager.domains.characterDomain.services.SkillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArmourRulesTest {
    private ArmourRepository armourRepository;
    private ArmourRules armourRules;

    @BeforeEach
    void setUp() {
        armourRepository = mock(ArmourRepository.class);
        armourRules = new ArmourRules(armourRepository);
        when(armourRepository.findAll()).thenReturn(List.of(
                catalogArmour(1L, "Padded Armor", ArmourCategory.LIGHT, 1, 3, 10, 0, 1, 2, Money.MoneyCategory.SILVER),
                catalogArmour(2L, "Leather Armor", ArmourCategory.LIGHT, 1, 4, 10, 0, 1, 2, Money.MoneyCategory.GOLD),
                catalogArmour(3L, "Studded Leather", ArmourCategory.LIGHT, 2, 3, 12, 0, 1, 3, Money.MoneyCategory.GOLD),
                catalogArmour(4L, "Chain Shirt", ArmourCategory.LIGHT, 2, 3, 12, 0, 1, 5, Money.MoneyCategory.GOLD),
                catalogArmour(5L, "Hide Armor", ArmourCategory.MEDIUM, 3, 2, 14, -5, 2, 2, Money.MoneyCategory.GOLD),
                catalogArmour(6L, "Chain Mail", ArmourCategory.MEDIUM, 4, 1, 14, -5, 2, 6, Money.MoneyCategory.GOLD),
                catalogArmour(7L, "Breastplate", ArmourCategory.MEDIUM, 4, 1, 14, 0, 2, 8, Money.MoneyCategory.GOLD),
                catalogArmour(8L, "Half Plate", ArmourCategory.HEAVY, 5, 1, 16, -10, 3, 18, Money.MoneyCategory.GOLD),
                catalogArmour(9L, "Full Plate", ArmourCategory.HEAVY, 6, 0, 18, -10, 4, 30, Money.MoneyCategory.GOLD)
        ));
    }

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
    void databaseArmourCatalogueProvidesEntriesAndPurchasesEnforceStrengthAndFunds() {
        Character character = characterWithDexterity(10, 1, Map.of());
        character.getAttributes().put(Attribute.STRENGTH, 10);
        character.setMoney(new Money(0, Money.MoneyCategory.COPPER));

        List<Armour> catalogue = armourRepository.findAll();
        Armour fullPlate = catalogue.stream().filter(item -> item.getCatalogId().equals(9L)).findFirst().orElseThrow();
        assertEquals(9, catalogue.size());
        assertEquals("Full Plate", fullPlate.getName());
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> armourRules.buyArmour(character, fullPlate)).getMessage().contains("Strength 18"));

        Character brokeCharacter = characterWithDexterity(10, 1, Map.of());
        brokeCharacter.setMoney(new Money(0, Money.MoneyCategory.COPPER));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> armourRules.buyArmour(brokeCharacter, fullPlate)).getMessage().contains("Not enough money"));
    }

    @Test
    void buyingArmourAddsItToUnifiedInventoryAndDeductsItsPrice() {
        Character character = characterWithDexterity(12, 1, Map.of());
        character.getAttributes().put(Attribute.STRENGTH, 10);

        armourRules.buyArmour(character, paddedArmour());

        assertEquals(1, character.getInventory().size());
        assertInstanceOf(Armour.class, character.getInventory().get(0));
        assertEquals("Padded Armor", character.getInventory().get(0).getName());
        assertEquals(1, character.getInventory().get(0).getVolum());
        assertNotNull(character.getInventory().get(0).getId());
        assertEquals(1480, character.getMoney().toCopperPieces());
        assertEquals(Money.MoneyCategory.COPPER, character.getMoney().getCategory());
    }

    @Test
    void buyingArmourRejectsUnknownArmourLowStrengthInsufficientBulkAndFunds() {
        Character character = characterWithDexterity(10, 1, Map.of());
        character.getAttributes().put(Attribute.STRENGTH, 10);

        Armour fullPlate = catalogArmour(9L, "Full Plate", ArmourCategory.HEAVY, 6, 0, 18,
                -10, 4, 30, Money.MoneyCategory.GOLD);
        assertThrows(IllegalArgumentException.class, () -> armourRules.buyArmour(character, fullPlate));

        character.setInventory(List.of(new InventoryItem("Heavy crate", 10)));
        assertThrows(IllegalArgumentException.class, () -> armourRules.buyArmour(character, paddedArmour()));

        character.setInventory(List.of());
        character.setMoney(new Money(0, Money.MoneyCategory.COPPER));
        assertThrows(IllegalArgumentException.class, () -> armourRules.buyArmour(character, paddedArmour()));
    }

    @Test
    void equipUnequipAndRemoveArmourKeepEquippedStateConsistent() {
        Character character = characterWithDexterity(12, 1, Map.of());
        character.getAttributes().put(Attribute.STRENGTH, 10);
        armourRules.buyArmour(character, paddedArmour());
        Armour bought = (Armour) character.getInventory().get(0);

        armourRules.equipArmour(character, bought.getId());
        assertSame(bought, character.getArmourEquiped());
        assertTrue(bought.isEquipped());

        armourRules.unequipArmour(character);
        assertNull(character.getArmourEquiped());
        assertFalse(bought.isEquipped());

        armourRules.equipArmour(character, bought.getId());
        character.removeInventoryItem(bought.getId());
        assertTrue(character.getInventory().isEmpty());
        assertNull(character.getArmourEquiped());
    }

    @Test
    void equipmentOperationsRejectUnknownInventoryIds() {
        Character character = characterWithDexterity(12, 1, Map.of());
        UUID missingInventoryItemId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> armourRules.equipArmour(character, missingInventoryItemId));
        assertThrows(IllegalArgumentException.class, () -> character.removeInventoryItem(missingInventoryItemId));
    }

    @Test
    void buyingArmourRejectsAnUnknownCatalogueIdAtTheApplicationBoundary() {
        UUID ownerId = UUID.randomUUID();
        Character character = characterWithDexterity(12, 1, Map.of());
        character.setOwnerID(ownerId);
        CharacterRepository characterRepository = mock(CharacterRepository.class);
        when(characterRepository.findById(1L)).thenReturn(Optional.of(character));
        CharacterService service = new CharacterService(
                mock(CharacterFactory.class), characterRepository, mock(CharacterClassRepository.class),
                mock(AncestryRepository.class), mock(BibliographyRepository.class), armourRepository,
                armourRules, mock(SkillService.class));

        assertThrows(IllegalArgumentException.class, () -> service.buyArmour(1L, 99L, ownerId));
    }

    @Test
    void synchronizingArmourIdsKeepsEquippedArmourLinkedToItsInventoryItem() {
        Character character = characterWithDexterity(12, 1, Map.of());
        Armour armour = armour(ArmourCategory.LIGHT, 1, 3, 10, 1);
        armour.setId(null);
        character.setInventory(List.of(armour));
        character.setArmourEquiped(armour);

        armourRules.synchronizeArmourIdentities(character);

        assertNotNull(armour.getId());
        assertSame(armour, character.getArmourEquiped());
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

        assertThrows(IllegalStateException.class, () -> armourRules.buyArmour(character, paddedArmour()));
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
        armour.setBulk(bulk);
        return armour;
    }

    private Armour catalogArmour(Long id, String name, ArmourCategory category, int bonus, int maxDexBonus,
                                 int strengthRequired, int speedPenalty, int bulk, int price,
                                 Money.MoneyCategory denomination) {
        Armour armour = armour(category, bonus, maxDexBonus, strengthRequired, bulk);
        armour.setCatalogId(id);
        armour.setName(name);
        armour.setSpeedDebuffer(speedPenalty);
        armour.setPriceGold(new Money(price, denomination));
        return armour;
    }

    private Armour paddedArmour() {
        return catalogArmour(1L, "Padded Armor", ArmourCategory.LIGHT, 1, 3, 10,
                0, 1, 2, Money.MoneyCategory.SILVER);
    }
}
