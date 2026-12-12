package com.allan.rpg_manager.infrastructure.adapter.outbound.persistence.mapper;

import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.valueObjects.Armour;
import com.allan.rpg_manager.application.dtos.character.ArmourResponse;
import com.allan.rpg_manager.infrastructure.adapter.outbound.entity.character.ArmourCatalogEntity;
import org.springframework.stereotype.Component;

@Component
public class ArmourMapper {
    public ArmourResponse toResponse(Armour armour) {
        return new ArmourResponse(armour.getCatalogId(), armour.getName(), armour.getCategory(),
                armour.getPriceGold().getValue(), armour.getPriceGold().getCategory(), armour.getBonusCA(),
                armour.getMaxDexBonus(), armour.getStrenghtNeeded(), armour.getSpeedDebuffer(), armour.getVolum());
    }

    public Armour toDomain(ArmourCatalogEntity entity) {
        Armour armour = new Armour();
        armour.setCatalogId(entity.getId());
        armour.setName(entity.getName());
        armour.setCategory(entity.getCategory());
        armour.setBonusCA(entity.getBonusCA());
        armour.setMaxDexBonus(entity.getMaxDexBonus());
        armour.setStrenghtNeeded(entity.getStrengthNeeded());
        armour.setSpeedDebuffer(entity.getSpeedDebuffer());
        armour.setTestDebuffer(entity.getTestDebuffer());
        armour.setVolum(entity.getBulk());
        armour.setBulk(entity.getBulk());
        armour.setTrait(entity.getTrait());
        armour.setGroup(entity.getArmourGroup());
        armour.setPriceGold(new Money(entity.getPrice(), entity.getDenomination()));
        return armour;
    }
}
