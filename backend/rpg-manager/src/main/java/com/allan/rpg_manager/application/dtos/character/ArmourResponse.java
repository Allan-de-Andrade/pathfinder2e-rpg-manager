package com.allan.rpg_manager.application.dtos.character;

import com.allan.rpg_manager.domains.characterDomain.Money;
import com.allan.rpg_manager.domains.characterDomain.enums.ArmourCategory;

public record ArmourResponse(Long id, String name, ArmourCategory category, int price,
                             Money.MoneyCategory denomination, int bonusCA, int maxDexBonus,
                             int strengthRequired, int speedPenalty, int bulk) { }
