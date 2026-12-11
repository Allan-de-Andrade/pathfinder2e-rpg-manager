package com.allan.rpg_manager.application.services;

import com.allan.rpg_manager.application.dtos.character.requests.CreateCharacterRequest;
import com.allan.rpg_manager.application.dtos.character.requests.CharacterCreationPreviewRequest;
import com.allan.rpg_manager.application.dtos.character.CharacterCreationPreviewResponse;
import com.allan.rpg_manager.application.dtos.character.requests.UpdateCharacterRequest;
import com.allan.rpg_manager.application.port.in.character.CharacterUseCase;
import com.allan.rpg_manager.application.port.out.character.*;
import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.CharacterFactory;
import com.allan.rpg_manager.domains.characterDomain.Skill;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.enums.SkillType;
import com.allan.rpg_manager.domains.characterDomain.services.AttributeRules;
import com.allan.rpg_manager.domains.characterDomain.services.ArmourRules;
import com.allan.rpg_manager.domains.characterDomain.services.SkillService;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Ancestry;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Bibliography;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.CharacterClass;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.InventoryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.*;
@Service
public class CharacterService implements CharacterUseCase {
    private final AttributeRules attributeRules = new AttributeRules();
    private final CharacterFactory characterFactory;
    private final CharacterRepository characterRepository;
    private final CharacterClassRepository classRepository;
    private final AncestryRepository ancestryRepository;
    private final BibliographyRepository bibliographyRepository;
    private final ArmourRules armourRules;
    private final SkillService skillService;

    public CharacterService(CharacterFactory characterFactory, CharacterRepository characterRepository, CharacterClassRepository classRepository, AncestryRepository ancestryRepository, BibliographyRepository bibliographyRepository, ArmourRules armourRules, SkillService skillService) {
        this.characterFactory = characterFactory;
        this.characterRepository = characterRepository;
        this.classRepository = classRepository;
        this.ancestryRepository = ancestryRepository;
        this.bibliographyRepository = bibliographyRepository;
        this.armourRules = armourRules;
        this.skillService = skillService;
    }

    @Override
    public Page<Character> findAll(UUID userId, Pageable pageable) {
        return characterRepository.findAllCharactersByUserId(userId, pageable);
    }

    @Override
    public Character findById(UUID userId, Long characterId) throws AccessDeniedException {
        Optional<Character> character = characterRepository.findById(characterId);
        if (character.isEmpty())
            throw new BadCredentialsException("Character can't be empty");

        if (character.get().getOwnerID().equals(userId))
            return character.get();
        else
            throw new AccessDeniedException("you don't have access this character");
    }

    @Override
    public Map<Attribute, Integer> generateModifiers(Map<Attribute, Integer> attributes) {
        if (attributes.size() != Attribute.values().length)
            throw new IllegalArgumentException("none of attributes can't be empty");
        else {
            Map<Attribute, Integer> modifiers = new HashMap<>();
            attributes.forEach((attribute, value) -> {
                int modifier = attributeRules.calculateModifier(value);
                modifiers.put(attribute, modifier);
            });
            return modifiers;
        }
    }

    @Override
    public Character newCharacter(CreateCharacterRequest request, UUID user) {
        if (request == null)
            throw new IllegalArgumentException("request can't be null");

        CharacterClass characterClass = classRepository.findById(request.classId())
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));
        Ancestry ancestry = ancestryRepository.findById(request.ancestryId())
                .orElseThrow(() -> new IllegalArgumentException("Ancestry not found"));
        Bibliography bibliography = bibliographyRepository.findById(request.bibliographyId())
                .orElseThrow(() -> new IllegalArgumentException("Bibliography not found"));

        Character character = characterFactory.create(
                user,
                request.name(),
                request.backstory(),
                request.level(),
                request.attributes(),
                request.primaryAttribute(),
                request.ancestryFreeBoosts(),
                request.skillsExtra(),
                characterClass,
                ancestry,
                bibliography
        );

        characterRepository.save(character);
        return character;
    }

    @Override
        public CharacterCreationPreviewResponse previewCreation(CharacterCreationPreviewRequest request) {
            if (request == null || request.attributes() == null || request.attributes().size() != Attribute.values().length
                    || request.attributes().values().stream().anyMatch(Objects::isNull)) {
                throw new IllegalArgumentException("all base attributes are required for creation preview");
            }

            CharacterClass characterClass = classRepository.findById(request.classId())
                    .orElseThrow(() -> new IllegalArgumentException("Class not found"));
            Ancestry ancestry = ancestryRepository.findById(request.ancestryId())
                    .orElseThrow(() -> new IllegalArgumentException("Ancestry not found"));
            Bibliography bibliography = bibliographyRepository.findById(request.bibliographyId())
                    .orElseThrow(() -> new IllegalArgumentException("Bibliography not found"));

            if (characterClass.allowsPrimaryAttribute(request.primaryAttribute())) {
                throw new IllegalArgumentException("selected primary attribute is not allowed for this class");
            }

            Map<Attribute, Integer> finalAttributes = attributeRules.calculateAttributes(
                    request.attributes(),
                    ancestry,
                    bibliography,
                    request.primaryAttribute(),
                    request.ancestryFreeBoosts()
        );
        return new CharacterCreationPreviewResponse(
                skillService.calculateExtraSkillsAvailable(characterClass, finalAttributes)
        );
    }

    @Override
    public Character update(UpdateCharacterRequest request, Long c_id, UUID user_id) throws AccessDeniedException {
        Optional<Character> verifyCharacter = characterRepository.findById(c_id);
        verifyUpdateRequest(request, verifyCharacter, user_id);

        Character character = verifyCharacter.get();
        character.setName(request.name());
        character.setBackstory(request.backstory());
        character.setLevel(request.level());
        character.setAttributes(new EnumMap<>(request.attributes()));
        character.setSkills(request.skills().stream().collect(java.util.stream.Collectors.toMap(
                Skill::getType,
                skill -> new Skill(skill.getType(), skill.getProficiency()),
                (first, ignored) -> first,
                () -> new EnumMap<>(SkillType.class)
        )));
        skillService.applyProficiencies(character.getSkills(), character.getCharacterClass().fixedSkills());
        skillService.applyProficiencies(character.getSkills(), character.getBibliography().skills());

        int recalculatedMaxHealth = attributeRules.calculateMaxHealthPoints(character);
        character.setMaxHealth(recalculatedMaxHealth);
        character.setCurrentHealth(Math.clamp(request.currentHealth(), 0, recalculatedMaxHealth));
        return characterRepository.update(character, c_id);
    }

    private void verifyUpdateRequest(UpdateCharacterRequest request, Optional<Character> verifyCharacter,UUID user_id) throws AccessDeniedException {

        if (request == null)
            throw new IllegalArgumentException("request can't be null");

        if (verifyCharacter.isEmpty())
            throw new IllegalArgumentException("can't found character with this id");

        if (!verifyCharacter.get().getOwnerID().equals(user_id))
            throw new AccessDeniedException("you can't update a character it's not yours");

        if (request.level() < 1)
            throw new IllegalArgumentException("Level must be at least 1");

        if (request.attributes() == null || request.attributes().size() != Attribute.values().length
                || request.attributes().values().stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("all six attributes are required");
        }

        if (request.skills() == null || request.skills().size() != SkillType.values().length
                || request.skills().stream().anyMatch(skill -> skill == null || skill.getType() == null || skill.getProficiency() == null)
                || request.skills().stream().map(Skill::getType).distinct().count() != SkillType.values().length) {
            throw new IllegalArgumentException("all skills must be supplied exactly once");
        }
    }

    @Override
    public void delete(Long idDelete, UUID userId) throws AccessDeniedException {
        Optional<Character> character = characterRepository.findById(idDelete);
        if (character.isEmpty())
            throw new IllegalArgumentException("can't found character with this idDelete");
        else if (!character.get().getOwnerID().equals(userId)) {
            throw new AccessDeniedException("you can't delete character it's not yours");
        } else {
            characterRepository.delete(idDelete);
        }
    }

    @Override
    public Character buyArmour(Long characterId, String armourId, UUID userId) throws AccessDeniedException {
        Character character = findById(userId, characterId);
        armourRules.buyArmour(character, armourId);
        return characterRepository.update(character, characterId);
    }

    @Override
    public Character equipArmour(Long characterId, int inventoryIndex, UUID userId) throws AccessDeniedException {
        Character character = findById(userId, characterId);
        armourRules.equipArmour(character, inventoryIndex);
        return characterRepository.update(character, characterId);
    }

    @Override
    public Character unequipArmour(Long characterId, UUID userId) throws AccessDeniedException {
        Character character = findById(userId, characterId);
        armourRules.unequipArmour(character);
        return characterRepository.update(character, characterId);
    }

    @Override
    public Character removeArmour(Long characterId, int inventoryIndex, UUID userId) throws AccessDeniedException {
        Character character = findById(userId, characterId);
        armourRules.removeArmour(character, inventoryIndex);
        return characterRepository.update(character, characterId);
    }

    @Override
    public Character removeInventoryItem(Long characterId, int inventoryIndex, UUID userId) throws AccessDeniedException {
        Character character = findById(userId, characterId);
        character.removeInventoryItem(inventoryIndex);
        return characterRepository.update(character, characterId);
    }

    @Override
    public Character addInventoryItem(Long characterId, String name, double bulk, UUID userId) throws AccessDeniedException {
        Character character = findById(userId, characterId);
        character.addItem(new InventoryItem(name, bulk));
        return characterRepository.update(character, characterId);
    }
}
