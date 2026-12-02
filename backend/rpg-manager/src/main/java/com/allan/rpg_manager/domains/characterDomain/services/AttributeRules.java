package com.allan.rpg_manager.domains.characterDomain.services;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.allan.rpg_manager.domains.characterDomain.valueObjects.Ancestry;
import com.allan.rpg_manager.domains.characterDomain.enums.Attribute;
import com.allan.rpg_manager.domains.characterDomain.Character;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.CharacterClass;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Bibliography;
import org.springframework.stereotype.Service;

@Service
//Classe responsavel por gerir as regras dos atributos principais e secundarios do personagem
public class AttributeRules {
    //Calcula os modificadores de atributos, ex:8 = -1, 10 = +0, 12 = +1 ...
    public Integer calculateModifier(Integer value){
        return (int) Math.floor(value / 2 - 5);
    }

    public int calculateExtraSkillsAvailable(CharacterClass characterClass, Map<Attribute, Integer> attributes) {
        return characterClass.skillsExtra() + calculateModifier(attributes.get(Attribute.INTELLIGENCE));
    }

    //Calcula os pontos de vida maximos de personagens considerando a Classe,
    //Ancestralidade,Level e modificadores de constituição
    public Integer calculateMaxHealthPoints(Character character) {
        Ancestry ancestry = character.getAncestry();
        CharacterClass characterClass = character.getCharacterClass();
        Integer constitutionValue = character.getAttributes().get(Attribute.CONSTITUTION);

        Integer healthPoints = ancestry.healthPoints() + characterClass.healthPoints();
        healthPoints += this.calculateModifier(constitutionValue);
        healthPoints += characterClass.healthPoints() * (character.getLevel() - 1);
        return healthPoints;
    }

    //calcula os atributos considerando os bônus/debuffers de Ancestralidade,Classe e Bibliografia
    public Map<Attribute,Integer> calculateAttributes(Character character){
        return calculateAttributes(character, List.of());
    }

    public Map<Attribute,Integer> calculateAttributes(Character character, List<Attribute> ancestryFreeBoosts){
        Attribute primaryAttribute = character.getPrimaryAttribute() == null
                ? character.getCharacterClass().primaryAttribute()
                : character.getPrimaryAttribute();
        return calculateAttributes(
                character.getAttributes(),
                character.getAncestry(),
                character.getBibliography(),
                primaryAttribute,
                ancestryFreeBoosts
        );
    }

    public Map<Attribute,Integer> calculateAttributes(
            Map<Attribute,Integer> baseAttributes,
            Ancestry ancestry,
            Bibliography bibliography,
            Attribute primaryAttribute,
            List<Attribute> ancestryFreeBoosts) {
        Map<Attribute,Integer> attributesModifieds = new HashMap<>(baseAttributes);

        List<Attribute> bibliographyBonus = bibliography.attributesFixedBuffer();
        List<Attribute> ancestryBonus = ancestry.attributesBonus() == null
                ? List.of()
                : ancestry.attributesBonus();
        List<Attribute> selectedAncestryBoosts = ancestryFreeBoosts == null ? List.of() : ancestryFreeBoosts;
        int expectedFreeBoosts = ancestry.attributeFreeBoosts();
        if (selectedAncestryBoosts.size() != expectedFreeBoosts) {
            throw new IllegalArgumentException("ancestry requires exactly " + expectedFreeBoosts + " free attribute boosts");
        }
        Set<Attribute> uniqueBoosts = new HashSet<>(ancestryBonus);
        for (Attribute attribute : selectedAncestryBoosts) {
            if (attribute == null || !uniqueBoosts.add(attribute)) {
                throw new IllegalArgumentException("ancestry attribute boosts must be distinct");
            }
        }
        Attribute bibliographyFreeBonus = bibliography.attributeFreeBuffer();

        for (Attribute attribute : bibliographyBonus)
            returnBonusSum(attributesModifieds, attribute, true);


        for(Attribute attribute: ancestryBonus)
            returnBonusSum(attributesModifieds, attribute, true);

        for (Attribute attribute : selectedAncestryBoosts)
            returnBonusSum(attributesModifieds, attribute, true);

        ancestry.attributeDebuffer().ifPresent
                (debuffer-> returnBonusSum(attributesModifieds,debuffer,false));

        returnBonusSum(attributesModifieds,primaryAttribute,true);
        returnBonusSum(attributesModifieds,bibliographyFreeBonus,true);
        return attributesModifieds;
    }

    //Retorna os atributos somado com o bonus
    private Map<Attribute,Integer> returnBonusSum(Map<Attribute,Integer>attributes,Attribute attributeBuffer,boolean increase){
        int attributeValue = attributes.get(attributeBuffer);
        int bonus = calculateAttributeBonus(attributeValue, increase);
        attributes.compute(attributeBuffer,(k,v) ->attributeValue + bonus);
        return attributes;
    }

    //Calcula quanto vai  ser o bonus/penalidade depedendo do valor do attributo
    public Integer calculateAttributeBonus(int attributeValue,boolean increase) {
        int bonus = 0;
        if(attributeValue >= 18){
            bonus +=(increase ? 1 : -1);
        }
        else{
            bonus +=2 * (increase ? 1 : -1);
        }
        return bonus;
    }
}
