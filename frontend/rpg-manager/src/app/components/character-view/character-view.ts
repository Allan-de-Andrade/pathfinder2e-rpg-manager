import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { CharacterService } from '../../services/character-service';
import { Attribute } from '../../models/Attributes';
import { CharacterSkillsTable } from './character-skills-table';
import { DeleteDialogue } from './delete-dialogue';

import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatDialog } from '@angular/material/dialog';

@Component({
  selector: 'app-character-view',
  standalone: true,
  imports: [
    RouterLink,
    ReactiveFormsModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatProgressBarModule,
    CharacterSkillsTable,
  ],
  templateUrl: './character-view.html',
  styleUrl: './character-view.css',
})
export class CharacterView implements OnInit {

  activeRoute = inject(ActivatedRoute);
  private readonly formBuilder = inject(FormBuilder);
  private service = inject(CharacterService);
  private cdr = inject(ChangeDetectorRef);
  readonly dialogue = inject(MatDialog);
  characterData: any;
  saving = false;
  saveError = '';
  saveSuccess = false;
  skillProficiencies: Record<string, string> = {};
  readonly attributeControlNames: Record<Attribute, string> = {
    [Attribute.STRENGTH]: 'strength',
    [Attribute.DEXTERITY]: 'dexterity',
    [Attribute.CONSTITUTION]: 'constitution',
    [Attribute.INTELLIGENCE]: 'intelligence',
    [Attribute.WISDOM]: 'wisdom',
    [Attribute.CHARISMA]: 'charisma',
  };
  readonly editForm = this.formBuilder.group({
    name: ['', Validators.required],
    backstory: [''],
    level: [1, [Validators.required, Validators.min(1)]],
    currentHealth: [0, [Validators.required, Validators.min(0)]],
    attributes: this.formBuilder.group({
      strength: [10, Validators.required],
      dexterity: [10, Validators.required],
      constitution: [10, Validators.required],
      intelligence: [10, Validators.required],
      wisdom: [10, Validators.required],
      charisma: [10, Validators.required],
    }),
  });
  attributesName: Attribute[] = [
    Attribute.STRENGTH,
    Attribute.DEXTERITY,
    Attribute.CONSTITUTION,
    Attribute.INTELLIGENCE,
    Attribute.WISDOM,
    Attribute.CHARISMA,
  ];
  readonly attributeLabels: Record<Attribute, string> = {
    [Attribute.STRENGTH]: 'Força',
    [Attribute.DEXTERITY]: 'Destreza',
    [Attribute.CONSTITUTION]: 'Constituição',
    [Attribute.INTELLIGENCE]: 'Inteligência',
    [Attribute.WISDOM]: 'Sabedoria',
    [Attribute.CHARISMA]: 'Carisma',
  };
  readonly attributeAbbreviations: Record<Attribute, string> = {
    [Attribute.STRENGTH]: 'FOR',
    [Attribute.DEXTERITY]: 'DES',
    [Attribute.CONSTITUTION]: 'CON',
    [Attribute.INTELLIGENCE]: 'INT',
    [Attribute.WISDOM]: 'SAB',
    [Attribute.CHARISMA]: 'CAR',
  };
  get healthPercentage(): number {
    const max = Number(this.characterData?.maxHealth ?? 0);
    const current = Number(this.editForm.controls.currentHealth.value ?? this.characterData?.currentHealth ?? 0);
    if (max <= 0) return 0;
    return Math.max(0, Math.min(100, (current / max) * 100));
  }

  get primaryAttribute(): Attribute | null {
    return (this.characterData?.primaryAttribute as Attribute | undefined) ?? null;
  }

  formatModifier(value: number): string {
    return value >= 0 ? `+${value}` : String(value);
  }

  ngOnInit(): void {

    const characterId = String(this.activeRoute.snapshot.paramMap.get('id'));

    this.service.findById(characterId).subscribe({
      next: (data) => {
        this.characterData = data;
        this.populateEditor(data);
        this.cdr.detectChanges();
      },
      error: (e) => {
        console.log(e);
        this.cdr.detectChanges();
      }
    });
  }
  openDeleteDialogue(): void {
    const characterId = this.activeRoute.snapshot.paramMap.get('id');
    this.dialogue.open(DeleteDialogue, { data: { characterId } });
  }

  private populateEditor(data: any): void {
    this.editForm.patchValue({
      name: data.name ?? '',
      backstory: data.backstory ?? '',
      level: data.level ?? 1,
      currentHealth: data.currentHealth ?? 0,
      attributes: {
        strength: data.attributes?.[Attribute.STRENGTH] ?? 10,
        dexterity: data.attributes?.[Attribute.DEXTERITY] ?? 10,
        constitution: data.attributes?.[Attribute.CONSTITUTION] ?? 10,
        intelligence: data.attributes?.[Attribute.INTELLIGENCE] ?? 10,
        wisdom: data.attributes?.[Attribute.WISDOM] ?? 10,
        charisma: data.attributes?.[Attribute.CHARISMA] ?? 10,
      },
    });
    this.skillProficiencies = Object.fromEntries(
      Object.entries(data.skills ?? {}).map(([type, skill]: [string, any]) => [type, skill?.proficiency ?? 'UNTRAINED'])
    );
    this.saveError = '';
    this.saveSuccess = false;
  }

  onProficiencyChange(change: { type: string; proficiency: string }): void {
    this.skillProficiencies = { ...this.skillProficiencies, [change.type]: change.proficiency };
  }

  applyChanges(): void {
    if (this.editForm.invalid || this.saving || !this.characterData) {
      this.editForm.markAllAsTouched();
      return;
    }

    const characterId = String(this.characterData.id ?? this.activeRoute.snapshot.paramMap.get('id'));
    const value = this.editForm.getRawValue();
    const request = {
      name: value.name,
      backstory: value.backstory,
      level: Number(value.level),
      currentHealth: Number(value.currentHealth),
      attributes: {
        [Attribute.STRENGTH]: Number(value.attributes.strength),
        [Attribute.DEXTERITY]: Number(value.attributes.dexterity),
        [Attribute.CONSTITUTION]: Number(value.attributes.constitution),
        [Attribute.INTELLIGENCE]: Number(value.attributes.intelligence),
        [Attribute.WISDOM]: Number(value.attributes.wisdom),
        [Attribute.CHARISMA]: Number(value.attributes.charisma),
      },
      skills: Object.entries(this.skillProficiencies).map(([type, proficiency]) => ({ type, proficiency })),
    };

    this.saving = true;
    this.saveError = '';
    this.saveSuccess = false;
    this.service.update(characterId, request).subscribe({
      next: updatedCharacter => {
        this.characterData = updatedCharacter;
        this.populateEditor(updatedCharacter);
        this.saving = false;
        this.saveSuccess = true;
        this.cdr.detectChanges();
      },
      error: () => {
        this.saveError = 'Não foi possível aplicar as alterações. Confira os dados e tente novamente.';
        this.saving = false;
        this.cdr.detectChanges();
      },
    });
  }
}
