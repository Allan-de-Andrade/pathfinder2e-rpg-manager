import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';

import { CharacterService } from '../../services/character-service';
import { Attribute } from '../../models/Attributes';
import { CharacterSkillsTable } from './character-skills-table';
import { DeleteDialogue } from './delete-dialogue';
import { normalizeSkillProficiency } from './skill-proficiency';

import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-character-view',
  standalone: true,
  imports: [
    RouterLink,
    ReactiveFormsModule,
    FormsModule,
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
  private readonly snackBar = inject(MatSnackBar);
  private service = inject(CharacterService);
  private cdr = inject(ChangeDetectorRef);
  readonly dialogue = inject(MatDialog);
  characterData: any;
  saving = false;
  skillProficiencies: Record<string, string> = {};
  armourOffers: any[] = [];
  buyingArmourId = '';
  itemName = '';
  itemBulk = 1;

  get skillsForTable(): any[] {
    return Object.values(this.characterData?.skills ?? {});
  }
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
    [Attribute.STRENGTH]: 'Strength',
    [Attribute.DEXTERITY]: 'Dexterity',
    [Attribute.CONSTITUTION]: 'Constitution',
    [Attribute.INTELLIGENCE]: 'Intelligence',
    [Attribute.WISDOM]: 'Wisdom',
    [Attribute.CHARISMA]: 'Charisma',
  };
  readonly attributeAbbreviations: Record<Attribute, string> = {
    [Attribute.STRENGTH]: 'STR',
    [Attribute.DEXTERITY]: 'DEX',
    [Attribute.CONSTITUTION]: 'CON',
    [Attribute.INTELLIGENCE]: 'INT',
    [Attribute.WISDOM]: 'WIS',
    [Attribute.CHARISMA]: 'CHA',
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
        this.loadArmourCatalog();
        this.cdr.detectChanges();
      },
      error: (e) => {
        console.log(e);
        this.cdr.detectChanges();
      }
    });
  }

  private loadArmourCatalog(): void {
    if (!this.characterData) return;
    this.service.armourCatalog(String(this.characterData.id)).subscribe({
      next: offers => { this.armourOffers = offers; this.cdr.detectChanges(); },
      error: error => console.error('Could not load armor purchase eligibility.', error),
    });
  }

  openArmourCatalog(dialog: HTMLDialogElement): void { dialog.showModal(); }
  closeArmourCatalog(dialog: HTMLDialogElement): void { dialog.close(); }

  buyArmour(armourId: string): void {
    if (!this.characterData || this.buyingArmourId) return;
    this.buyingArmourId = armourId;
    this.service.buyArmour(String(this.characterData.id), armourId).subscribe({
      next: data => { this.characterData = data; this.buyingArmourId = ''; this.loadArmourCatalog(); this.snackBar.open('Armor purchased.', 'Close', { duration: 3000 }); this.cdr.detectChanges(); },
      error: error => {
        this.buyingArmourId = '';
        const message = typeof error?.error?.message === 'string' && error.error.message.trim()
          ? error.error.message
          : typeof error?.error === 'string' && error.error.trim()
            ? error.error
          : 'Could not purchase this armor. Please try again.';
        this.snackBar.open(message, 'Close', { duration: 5000 });
        this.cdr.detectChanges();
      },
    });
  }

  equipArmour(inventoryIndex: number): void {
    if (!this.characterData) return;
    this.service.equipArmour(String(this.characterData.id), inventoryIndex).subscribe({
      next: data => { this.characterData = data; this.snackBar.open('Armor equipped.', 'Close', { duration: 3000 }); this.cdr.detectChanges(); },
      error: () => this.snackBar.open('Could not equip this armor.', 'Close', { duration: 4000 }),
    });
  }

  isArmourEquipped(armour: any): boolean {
    const equipped = this.characterData?.armourEquiped;
    return !!equipped && !!armour?.id && equipped.id === armour.id;
  }

  toggleArmour(inventoryIndex: number): void {
    const armour = this.characterData?.armourInventory?.[inventoryIndex];
    if (!armour) return;
    const characterId = String(this.characterData.id);
    const action = this.isArmourEquipped(armour)
      ? this.service.unequipArmour(characterId)
      : this.service.equipArmour(characterId, inventoryIndex);
    action.subscribe({
      next: data => { this.characterData = data; this.cdr.detectChanges(); },
      error: () => this.snackBar.open('Could not update equipped armor.', 'Close', { duration: 3500 }),
    });
  }

  removeArmour(inventoryIndex: number): void {
    if (!this.characterData) return;
    this.service.removeArmour(String(this.characterData.id), inventoryIndex).subscribe({
      next: data => { this.characterData = data; this.loadArmourCatalog(); this.snackBar.open('Armor removed.', 'Close', { duration: 3000 }); this.cdr.detectChanges(); },
      error: () => this.snackBar.open('Could not remove armor.', 'Close', { duration: 3500 }),
    });
  }

  removeInventoryItem(inventoryIndex: number): void {
    if (!this.characterData) return;
    this.service.removeInventoryItem(String(this.characterData.id), inventoryIndex).subscribe({
      next: data => { this.characterData = data; this.loadArmourCatalog(); this.snackBar.open('Item removed.', 'Close', { duration: 3000 }); this.cdr.detectChanges(); },
      error: () => this.snackBar.open('Could not remove item.', 'Close', { duration: 3500 }),
    });
  }

  offerPrices(offer: any): string {
    const copperPerCoin: Record<string, number> = { COPPER: 1, SILVER: 10, GOLD: 100 };
    const copperValue = Number(offer.price) * (copperPerCoin[offer.denomination] ?? 1);
    const amount = (value: number) => Number.isInteger(value) ? String(value) : value.toFixed(2);
    return `${amount(copperValue / 100)} gp · ${amount(copperValue / 10)} sp · ${amount(copperValue)} cp`;
  }
  addInventoryItem(): void {
    if (!this.itemName.trim() || !this.characterData) return;
    this.service.addInventoryItem(String(this.characterData.id), { name: this.itemName.trim(), bulk: Number(this.itemBulk) }).subscribe({
      next: data => {
        this.characterData = data;
        this.loadArmourCatalog();
        this.itemName = '';
        this.snackBar.open('Item added to inventory.', 'Close', { duration: 3000, panelClass: ['snackbar-success'] });
        this.cdr.detectChanges();
      },
      error: () => this.snackBar.open('Not enough carrying capacity for this item.', 'Close', { duration: 4000, panelClass: ['snackbar-error'] }),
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
    const skills = data.skills && typeof data.skills === 'object' ? data.skills : {};
    this.skillProficiencies = Object.fromEntries(Object.entries(skills).map(([type, skill]: [string, any]) => [type, normalizeSkillProficiency(skill) ?? 'UNTRAINED']));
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
    this.service.update(characterId, request).subscribe({
      next: updatedCharacter => {
        this.characterData = updatedCharacter;
        this.populateEditor(updatedCharacter);
        this.loadArmourCatalog();
        this.saving = false;
        this.cdr.detectChanges();
        this.snackBar.open('Changes saved.', 'Close', { duration: 3000, panelClass: ['snackbar-success'] })
      },
      error: () => {
        this.saving = false;
        this.cdr.detectChanges();
        this.snackBar.open('Could not save changes.', 'Close', { duration: 3000, panelClass: ['snackbar-error'] })
      },
    });
  }
}
