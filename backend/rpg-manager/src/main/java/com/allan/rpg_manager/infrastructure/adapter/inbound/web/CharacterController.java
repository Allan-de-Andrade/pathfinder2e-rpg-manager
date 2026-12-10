package com.allan.rpg_manager.infrastructure.adapter.inbound.web;

import com.allan.rpg_manager.application.dtos.character.requests.CreateCharacterRequest;
import com.allan.rpg_manager.application.dtos.character.requests.UpdateCharacterRequest;
import com.allan.rpg_manager.application.dtos.character.requests.CharacterCreationPreviewRequest;
import com.allan.rpg_manager.application.dtos.character.CharacterResponse;
import com.allan.rpg_manager.application.dtos.character.CharacterCreationPreviewResponse;
import com.allan.rpg_manager.application.port.in.character.CharacterUseCase;
import com.allan.rpg_manager.application.port.in.security.AuthenticatedUserPort;
import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.services.ArmourRules;
import com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.mapper.CharacterMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/character")
public class CharacterController {
    private final AuthenticatedUserPort authenticatedUserPort;
    private final CharacterUseCase characterUseCase;
    private final CharacterMapper characterMapper;
    private final ArmourRules armourRules;
    public CharacterController(AuthenticatedUserPort authenticatedUserPort, CharacterUseCase characterUseCase, CharacterMapper characterMapper, ArmourRules armourRules){
        this.authenticatedUserPort = authenticatedUserPort;
        this.characterUseCase = characterUseCase;
        this.characterMapper = characterMapper;
        this.armourRules = armourRules;
    }

    @GetMapping("/all")
    public ResponseEntity<List<CharacterResponse>> findAllCharacters(Authentication authentication, @RequestParam(defaultValue = "0",required = false,value = "page") int page,@RequestParam(defaultValue = "15", required = false,value = "size") int size){
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        PageRequest pageRequest = PageRequest.of(page,size);
        List<CharacterResponse> characters = characterUseCase.findAll(userId,pageRequest).
            stream().map(characterMapper::domainToResponse).toList();
        return ResponseEntity.ok(characters);
    }

    @GetMapping("/get/{characterId}")
    public ResponseEntity<CharacterResponse> findById(Authentication authentication,@PathVariable Long characterId) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        Character character = characterUseCase.findById(userId,characterId);
        CharacterResponse response = characterMapper.domainToResponse(character);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/modifiers")
    public ResponseEntity<Map<Attribute,Integer>> calculateModifiers(@RequestBody Map<Attribute,Integer> attributes){
        Map<Attribute,Integer> modifiers = characterUseCase.generateModifiers(attributes);
        return ResponseEntity.ok(modifiers);
    }

    @PostMapping("/creation-preview")
    public ResponseEntity<CharacterCreationPreviewResponse> previewCreation(@RequestBody CharacterCreationPreviewRequest request) {
        return ResponseEntity.ok(characterUseCase.previewCreation(request));
    }

    @PostMapping("/save")
    public ResponseEntity<CharacterResponse> save(@RequestBody CreateCharacterRequest request, Authentication authentication) {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        Character character = characterUseCase.newCharacter(request, userId);
        CharacterResponse characterResponse = characterMapper.domainToResponse(character);
        return ResponseEntity.status(HttpStatus.CREATED).body(characterResponse);
    }

    @GetMapping("/armour/catalog")
    public ResponseEntity<List<ArmourRules.ArmourOffer>> armourCatalog() {
        return ResponseEntity.ok(armourRules.availableArmour());
    }

    @GetMapping("/{characterId}/armour/catalog")
    public ResponseEntity<List<ArmourRules.ArmourOfferAvailability>> armourCatalogForCharacter(
            @PathVariable Long characterId, Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        Character character = characterUseCase.findById(userId, characterId);
        return ResponseEntity.ok(armourRules.availableArmour(character));
    }

    public record BuyArmourRequest(String armourId) {}

    @PostMapping("/{characterId}/armour/purchase")
    public ResponseEntity<CharacterResponse> buyArmour(@PathVariable Long characterId,
                                                        @RequestBody BuyArmourRequest request,
                                                        Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        Character character = characterUseCase.buyArmour(characterId, request.armourId(), userId);
        return ResponseEntity.ok(characterMapper.domainToResponse(character));
    }

    public record EquipArmourRequest(int inventoryIndex) {}

    @PostMapping("/{characterId}/armour/equip")
    public ResponseEntity<CharacterResponse> equipArmour(@PathVariable Long characterId,
                                                          @RequestBody EquipArmourRequest request,
                                                          Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        Character character = characterUseCase.equipArmour(characterId, request.inventoryIndex(), userId);
        return ResponseEntity.ok(characterMapper.domainToResponse(character));
    }

    @PostMapping("/{characterId}/armour/unequip")
    public ResponseEntity<CharacterResponse> unequipArmour(@PathVariable Long characterId, Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        return ResponseEntity.ok(characterMapper.domainToResponse(characterUseCase.unequipArmour(characterId, userId)));
    }

    public record InventoryIndexRequest(int inventoryIndex) {}

    @PostMapping("/{characterId}/armour/remove")
    public ResponseEntity<CharacterResponse> removeArmour(@PathVariable Long characterId,
                                                            @RequestBody InventoryIndexRequest request,
                                                            Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        return ResponseEntity.ok(characterMapper.domainToResponse(characterUseCase.removeArmour(characterId, request.inventoryIndex(), userId)));
    }

    public record AddItemRequest(String name, double bulk) {}

    @PostMapping("/{characterId}/inventory/items")
    public ResponseEntity<CharacterResponse> addInventoryItem(@PathVariable Long characterId,
                                                                @RequestBody AddItemRequest request,
                                                                Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        Character character = characterUseCase.addInventoryItem(characterId, request.name(), request.bulk(), userId);
        return ResponseEntity.ok(characterMapper.domainToResponse(character));
    }

    @PostMapping("/{characterId}/inventory/items/remove")
    public ResponseEntity<CharacterResponse> removeInventoryItem(@PathVariable Long characterId,
                                                                   @RequestBody InventoryIndexRequest request,
                                                                   Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        return ResponseEntity.ok(characterMapper.domainToResponse(characterUseCase.removeInventoryItem(characterId, request.inventoryIndex(), userId)));
    }
    @PutMapping("/update/{characterId}")
    public ResponseEntity<CharacterResponse> update(@PathVariable Long characterId,
                                                     @RequestBody UpdateCharacterRequest request,
                                                     Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        Character character = characterUseCase.update(request, characterId, userId);
        return ResponseEntity.ok(characterMapper.domainToResponse(character));
    }
    @DeleteMapping("/delete/{idCharacter}")
    public ResponseEntity<Void> delete(@PathVariable Long idCharacter,Authentication authentication) throws AccessDeniedException {
        UUID userId = authenticatedUserPort.getAuthenticatedUserId(authentication);
        characterUseCase.delete(idCharacter,userId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
