import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Attribute } from '../../models/Attributes';
import { normalizeSkillProficiency } from './skill-proficiency';
import { MatSelectModule } from '@angular/material/select';

export interface CharacterSkill {
  type: string;
  baseAttribute: Attribute;
  attributeModifier: number;
  value: number;
  proficiency?: string;
  trained?: boolean;
}

@Component({
  selector: 'character-skills-table',
  standalone: true,
  templateUrl: './character-skills-table.html',
  styleUrl: './character-skills-table.css',
  imports: [MatSelectModule],
})
export class CharacterSkillsTable {
  @Input() skills: CharacterSkill[] = [];
  @Input() editing = false;
  @Input() proficiencyValues: Record<string, string> = {};
  @Output() proficiencyChange = new EventEmitter<{ type: string; proficiency: string }>();

  readonly proficiencyOptions = [
    { value: 'UNTRAINED', label: 'Untrained' },
    { value: 'TRAINED', label: 'Trained' },
    { value: 'EXPERT', label: 'Expert' },
    { value: 'MASTER', label: 'Master' },
    { value: 'LEGENDARY', label: 'Legendary' },
  ];

  readonly attributeLabels: Record<Attribute, string> = {
    [Attribute.STRENGTH]: 'Strength',
    [Attribute.DEXTERITY]: 'Dexterity',
    [Attribute.CONSTITUTION]: 'Constitution',
    [Attribute.INTELLIGENCE]: 'Intelligence',
    [Attribute.WISDOM]: 'Wisdom',
    [Attribute.CHARISMA]: 'Charisma',
  };

  private readonly skillLabels: Record<string, string> = {
    ACROBATICS: 'Acrobatics',
    ARCANA: 'Arcana',
    ATHLETICS: 'Athletics',
    CRAFTING: 'Crafting',
    DECEPTION: 'Deception',
    DIPLOMACY: 'Diplomacy',
    INTIMIDATION: 'Intimidation',
    LORE: 'Lore',
    MEDICINE: 'Medicine',
    NATURE: 'Nature',
    OCCULTISM: 'Occultism',
    PERFORMANCE: 'Performance',
    RELIGION: 'Religion',
    SOCIETY: 'Society',
    STEALTH: 'Stealth',
    SURVIVAL: 'Survival',
    THIEVERY: 'Thievery',
  };
  get sortedSkills(): CharacterSkill[] {
    return [...this.skills].sort((left, right) => left.type.localeCompare(right.type));
  }

  skillName(type: string): string {
    return this.skillLabels[type] ?? type;
  }

  updateProficiency(type: string, proficiency: string): void {
    this.proficiencyChange.emit({ type, proficiency });
  }

  proficiencyFor(skill: CharacterSkill): string {
    return normalizeSkillProficiency(this.proficiencyValues[skill.type])
      ?? normalizeSkillProficiency(skill)
      ?? (skill.trained ? 'TRAINED' : 'UNTRAINED');
  }


  formatModifier(value: number): string {
    return value >= 0 ? `+${value}` : String(value);
  }
}
