import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Attribute } from '../../models/Attributes';

export interface CharacterSkillDetail {
  type: string;
  baseAttribute: Attribute;
  attributeModifier: number;
  value: number;
  trained: boolean;
}

@Component({
  selector: 'character-skills-table',
  standalone: true,
  templateUrl: './character-skills-table.html',
  styleUrl: './character-skills-table.css',
})
export class CharacterSkillsTable {
  @Input() skills: CharacterSkillDetail[] = [];
  @Input() editing = false;
  @Input() proficiencyValues: Record<string, string> = {};
  @Output() proficiencyChange = new EventEmitter<{ type: string; proficiency: string }>();

  readonly proficiencyOptions = [
    { value: 'UNTRAINED', label: 'Não treinada' },
    { value: 'TRAINED', label: 'Treinada' },
    { value: 'EXPERT', label: 'Especialista' },
    { value: 'MASTER', label: 'Mestre' },
    { value: 'LEGENDARY', label: 'Lendária' },
  ];

  readonly attributeLabels: Record<Attribute, string> = {
    [Attribute.STRENGTH]: 'Força',
    [Attribute.DEXTERITY]: 'Destreza',
    [Attribute.CONSTITUTION]: 'Constituição',
    [Attribute.INTELLIGENCE]: 'Inteligência',
    [Attribute.WISDOM]: 'Sabedoria',
    [Attribute.CHARISMA]: 'Carisma',
  };

  private readonly skillLabels: Record<string, string> = {
    ACROBATICS: 'Acrobacia',
    ARCANA: 'Arcanismo',
    ATHLETICS: 'Atletismo',
    CRAFTING: 'Manufatura',
    DECEPTION: 'Enganação',
    DIPLOMACY: 'Diplomacia',
    INTIMIDATION: 'Intimidação',
    LORE: 'Saber',
    MEDICINE: 'Medicina',
    NATURE: 'Natureza',
    OCCULTISM: 'Ocultismo',
    PERFORMANCE: 'Performance',
    RELIGION: 'Religião',
    SOCIETY: 'Sociedade',
    STEALTH: 'Furtividade',
    SURVIVAL: 'Sobrevivência',
    THIEVERY: 'Ladroagem',
  };

  get sortedSkills(): CharacterSkillDetail[] {
    return [...this.skills].sort((left, right) => left.type.localeCompare(right.type));
  }

  skillName(type: string): string {
    return this.skillLabels[type] ?? type;
  }

  updateProficiency(type: string, proficiency: string): void {
    this.proficiencyChange.emit({ type, proficiency });
  }

  formatModifier(value: number): string {
    return value >= 0 ? `+${value}` : String(value);
  }
}
