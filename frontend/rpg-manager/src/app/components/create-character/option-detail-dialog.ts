import { Component, inject } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import {
  MAT_DIALOG_DATA,
  MatDialogActions,
  MatDialogClose,
  MatDialogContent,
} from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatOption, MatSelect } from '@angular/material/select';
import { Attribute } from '../../models/Attributes';

export type OptionDialogKind = 'Class' | 'Ancestry' | 'Background';

export interface OptionDetailDialogData {
  option: Record<string, any>;
  kind: OptionDialogKind;
  ancestryFreeBoosts?: Attribute[];
  primaryAttribute?: Attribute | null;
  bibliographyAttribute?: Attribute | null;
}

export interface OptionDetailDialogResult {
  ancestryFreeBoosts: Attribute[];
  primaryAttribute: Attribute | null;
  bibliographyAttribute: Attribute | null;
}

@Component({
  selector: 'option-detail-dialog',
  standalone: true,
  imports: [
    MatDialogContent,
    MatDialogActions,
    MatDialogClose,
    MatButtonModule,
    MatFormFieldModule,
    MatSelect,
    MatOption,
    ReactiveFormsModule,
  ],
  templateUrl: './option-detail-dialog.html',
  styleUrl: './option-detail-dialog.css',
})
export class OptionDetailDialog {
  readonly data = inject(MAT_DIALOG_DATA) as OptionDetailDialogData;
  readonly attributeChoices = Object.values(Attribute);
  readonly attributeLabels: Record<Attribute, string> = {
    [Attribute.STRENGTH]: 'Strength',
    [Attribute.DEXTERITY]: 'Dexterity',
    [Attribute.CONSTITUTION]: 'Constitution',
    [Attribute.INTELLIGENCE]: 'Intelligence',
    [Attribute.WISDOM]: 'Wisdom',
    [Attribute.CHARISMA]: 'Charisma',
  };

  readonly freeBoostSelection = new FormControl<Attribute[]>(this.data.ancestryFreeBoosts ?? [], {
    nonNullable: true,
    validators: [control => {
      const selected = control.value;
      const required = this.freeBoostCount;
      if (selected.length !== required) return { ancestryBoostCount: { required, actual: selected.length } };
      if (new Set(selected).size !== selected.length || selected.some((attribute: Attribute) => this.fixedBoosts.includes(attribute))) {
        return { duplicateAncestryBoost: true };
      }
      return null;
    }],
  });
  readonly primaryAttributeSelection = new FormControl<Attribute | null>(this.initialPrimaryAttribute);
  readonly bibliographyAttributeSelection = new FormControl<Attribute | null>(this.data.bibliographyAttribute ?? null);

  get freeBoostCount(): number {
    return Number(this.data.option['attributeFreeBoosts'] ?? 0);
  }

  get primaryAttributeChoices(): Attribute[] {
    const configured = this.data.option['allowedPrimaryAttributes'] as Attribute[] | undefined;
    return configured?.length ? configured : [this.data.option['primaryAttribute'] as Attribute];
  }

  get initialPrimaryAttribute(): Attribute | null {
    const selected = this.data.primaryAttribute;
    return selected && this.primaryAttributeChoices.includes(selected)
      ? selected
      : this.primaryAttributeChoices[0] ?? null;
  }

  isPrimaryAttributeAllowed(): boolean {
    return this.primaryAttributeSelection.value !== null &&
      this.primaryAttributeChoices.includes(this.primaryAttributeSelection.value);
  }

  get fixedBoosts(): Attribute[] {
    return (this.data.option['attributesBonus'] ?? []) as Attribute[];
  }

  get fixedBoostSummary(): string {
    return this.fixedBoosts.length
      ? this.fixedBoosts.map(attribute => this.attributeLabels[attribute]).join(', ')
      : 'None';
  }

  isAttributeDisabled(attribute: Attribute): boolean {
    const selected = this.freeBoostSelection.value;
    return this.fixedBoosts.includes(attribute) ||
      (!selected.includes(attribute) && selected.length >= this.freeBoostCount);
  }

  confirmationResult(): OptionDetailDialogResult {
    return {
      ancestryFreeBoosts: this.freeBoostSelection.value,
      primaryAttribute: this.primaryAttributeSelection.value,
      bibliographyAttribute: this.bibliographyAttributeSelection.value,
    };
  }

  get details(): { label: string; value: string }[] {
    const hidden = new Set([
      'id', 'name', 'description', 'attributesbonus', 'attributefreeboosts',
      'primaryattribute', 'allowedprimaryattributes', 'fixedskills', 'skills',
      'attributesfixedbuffer', 'attributefreebuffer',
    ]);
    const details = Object.entries(this.data.option)
      .filter(([key, value]) => !hidden.has(key.toLowerCase()) && value !== null && value !== undefined && value !== '')
      .map(([label, value]) => ({
        label: label.replace(/([A-Z])/g, ' $1').replace(/^./, letter => letter.toUpperCase()),
        value: Array.isArray(value)
          ? value.map(item => typeof item === 'object' ? item.name ?? JSON.stringify(item) : item).join(', ')
          : typeof value === 'object' ? JSON.stringify(value) : String(value),
      }));

    if (this.data.kind === 'Class') {
      details.unshift({ label: 'Trained skills', value: this.formatSkills(this.data.option['fixedSkills']) });
    } else if (this.data.kind === 'Background') {
      details.unshift({ label: 'Trained skills', value: this.formatSkills(this.data.option['skills']) });
      const fixedBoosts = (this.data.option['attributesFixedBuffer'] ?? []) as Attribute[];
      if (fixedBoosts.length) {
        details.push({ label: 'Fixed attribute boosts', value: fixedBoosts.map(attribute => this.attributeLabels[attribute]).join(', ') });
      }
    }

    return details;
  }

  private formatSkills(skills: any[] | undefined): string {
    if (!skills?.length) return 'None';
    return skills.map(skill => {
      const type = typeof skill === 'string' ? skill : skill.type;
      const name = String(type ?? '').toLowerCase().replace(/\b\w/g, letter => letter.toUpperCase());
      const proficiency = typeof skill === 'string' ? '' : skill.proficiency;
      const rank = proficiency ? String(proficiency).toLowerCase().replace(/\b\w/g, letter => letter.toUpperCase()) : '';
      return rank ? `${name} (${rank})` : name;
    }).join(', ');
  }
}
