import {Component, inject} from '@angular/core';
import {AbstractControl, FormBuilder, ValidationErrors, Validators, FormsModule, ReactiveFormsModule} from '@angular/forms';
import {STEPPER_GLOBAL_OPTIONS} from '@angular/cdk/stepper';
import {MatButtonModule} from '@angular/material/button';
import {MatInputModule} from '@angular/material/input';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatStepperModule} from '@angular/material/stepper';
import {MatChipsModule} from '@angular/material/chips';
import { MatOption, MatSelect } from '@angular/material/select';
import { MatDialog } from '@angular/material/dialog';
import { CharacterService } from '../../services/character-service';
import { Character } from '../../models/Character';
import { Attribute } from '../../models/Attributes';
import { Router } from '@angular/router';
import { SkillType } from '../../models/SkillType';
import { C_Class } from '../../models/C_Class';
import { OptionDetailDialog, OptionDialogKind, OptionDetailDialogResult } from './option-detail-dialog';

type OptionKind = 'class' | 'ancestry' | 'bibliography';

interface AncestryOption {
  id: number;
  name: string;
  attributesBonus: Attribute[];
  attributeFreeBoosts: number;
  attributeDebuffer: Attribute | null;
}

/**
 * @title Stepper that displays errors in the steps
 */
@Component({
  selector: 'create-character',
  templateUrl: 'create-character.html',
  styleUrl: 'create-character.css',
  providers: [
    {
      provide: STEPPER_GLOBAL_OPTIONS,
      useValue: {showError: true},
    },
  ],
  imports: [
    MatStepperModule,
    FormsModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelect,
    MatOption,
    MatChipsModule
  ],
})
export class CreateCharacter {
  private _formBuilder = inject(FormBuilder);

  service = inject(CharacterService);
  router = inject(Router);
  private dialog = inject(MatDialog);

  classes:C_Class[] = [];
  races:AncestryOption[] = [];
  bibliographies:any[] = [];
  private confirmedOptions: Record<OptionKind, any> = { class: null, ancestry: null, bibliography: null };
  creationPreview: { extraSkillsAvailable: number } | null = null;
  private previewRequestId = 0;
  skillsAvailable:SkillType[] =  [
    SkillType.Acrobatics,
    SkillType.Arcana,
    SkillType.Athletics,
    SkillType.Crafting,
    SkillType.Deception,
    SkillType.Diplomacy,
    SkillType.Intimidation,
    SkillType.Medicine,
    SkillType.Nature,
    SkillType.Occultism,
    SkillType.Performance,
    SkillType.Religion,
    SkillType.Society,
    SkillType.Stealth,
    SkillType.Survival,
    SkillType.Thievery
  ];

  ngOnInit() {

    this.choicesForm.controls.ancestryFreeBoosts.setValidators((control: AbstractControl): ValidationErrors | null => {

      const ancestry = this.selectedAncestry;
      const selected = (control.value ?? []) as Attribute[];
      const fixed = ancestry?.attributesBonus ?? [];
      const required = ancestry?.attributeFreeBoosts ?? 0;

      if (selected.length !== required) return { ancestryBoostCount: { required, actual: selected.length } };
      if (new Set(selected).size !== selected.length || selected.some(attribute => fixed.includes(attribute))) {
        return { duplicateAncestryBoost: true };
      }
      return null;
    });
    this.attributesForm.valueChanges.subscribe(() => this.refreshCreationPreview());
    this.choicesForm.valueChanges.subscribe(() => {
      this.choicesForm.controls.ancestryFreeBoosts.updateValueAndValidity({ emitEvent: false });
      this.refreshCreationPreview();
    });

    this.service.listClasses().subscribe((data:C_Class[]) => {
      this.classes = data;
      this.refreshCreationPreview();
    });
    this.service.listRaces().subscribe((data:AncestryOption[]) => {
      this.races = data;
      this.choicesForm.controls.ancestryFreeBoosts.updateValueAndValidity({ emitEvent: false });
      this.refreshCreationPreview();
    });
    this.service.listBibliographies().subscribe((data:any) => {
      this.bibliographies = data;
      this.refreshCreationPreview();
    });
  }

  basicInfoForm = this._formBuilder.group({
    name: ['', Validators.required],
    backstory: ['', Validators.required],
    level: ['', Validators.required],
  });

  attributesForm = this._formBuilder.group({
    strength: ['', Validators.required],
    dexterity: ['', Validators.required],
    constitution: ['', Validators.required],
    intelligence: ['', Validators.required],
    wisdom: ['', Validators.required],
    charisma: ['', Validators.required],
  });

  choicesForm = this._formBuilder.group({
    classId: ['', Validators.required],
    ancestryId: ['', Validators.required],
    bibliographyId: ['', Validators.required],
    primaryAttribute: this._formBuilder.control<Attribute | null>(null, Validators.required),
    bibliographyAttribute: this._formBuilder.control<Attribute | null>(null),
    ancestryFreeBoosts: this._formBuilder.control<Attribute[]>([]),
  });

  skillsForm = this._formBuilder.group({
    skill:this._formBuilder.control<SkillType[]>([], [control => {
      const selected = (control.value ?? []) as SkillType[];
      const required = this.creationPreview?.extraSkillsAvailable;
      if (required === undefined) return { creationPreviewUnavailable: true };
      return selected.length === required ? null : { skillCount: { required, actual: selected.length } };
    }])
  });

  readonly attributeLabels: Record<Attribute, string> = {
    [Attribute.STRENGTH]: 'Strength',
    [Attribute.DEXTERITY]: 'Dexterity',
    [Attribute.CONSTITUTION]: 'Constitution',
    [Attribute.INTELLIGENCE]: 'Intelligence',
    [Attribute.WISDOM]: 'Wisdom',
    [Attribute.CHARISMA]: 'Charisma',
  };

  formatAttributes(attributes: Attribute[] | null | undefined): string {
    return attributes?.length ? attributes.map(attribute => this.attributeLabels[attribute]).join(', ') : 'None';
  }

  get selectedAncestry(): AncestryOption | undefined {
    const id = Number(this.choicesForm.controls.ancestryId.value);
    return this.races.find(ancestry => Number(ancestry.id) === id);
  }

  isSkillDisabled(skill: SkillType): boolean {
    const selected = this.skillsForm.controls.skill.value ?? [];
    const expected = this.creationPreview?.extraSkillsAvailable;
    return !selected.includes(skill) && (expected === undefined || selected.length >= expected);
  }

  private refreshSkillCountValidation(): void {
    this.skillsForm.controls.skill.updateValueAndValidity({ emitEvent: false });
  }

  public refreshCreationPreview(): void {
    const classId = this.choicesForm.controls.classId.value;
    const ancestryId = this.choicesForm.controls.ancestryId.value;
    const bibliographyId = this.choicesForm.controls.bibliographyId.value;
    const primaryAttribute = this.choicesForm.controls.primaryAttribute.value;

    if (!this.attributesForm.valid || !this.choicesForm.valid || !classId || !ancestryId || !bibliographyId || !primaryAttribute) {
      this.creationPreview = null;
      this.refreshSkillCountValidation();
      return;
    }

    const requestId = ++this.previewRequestId;
    const attributes: Record<Attribute, number> = {
      [Attribute.STRENGTH]: Number(this.attributesForm.controls.strength.value),
      [Attribute.DEXTERITY]: Number(this.attributesForm.controls.dexterity.value),
      [Attribute.CONSTITUTION]: Number(this.attributesForm.controls.constitution.value),
      [Attribute.INTELLIGENCE]: Number(this.attributesForm.controls.intelligence.value),
      [Attribute.WISDOM]: Number(this.attributesForm.controls.wisdom.value),
      [Attribute.CHARISMA]: Number(this.attributesForm.controls.charisma.value),
    };
    this.creationPreview = null;
    this.refreshSkillCountValidation();
    this.service.previewCreation({
      attributes,
      classId: Number(classId),
      ancestryId: Number(ancestryId),
      bibliographyId: Number(bibliographyId),
      primaryAttribute,
      ancestryFreeBoosts: this.choicesForm.controls.ancestryFreeBoosts.value ?? [],
      bibliographyAttribute: this.choicesForm.controls.bibliographyAttribute.value,
    }).subscribe({
      next: preview => {
        if (requestId !== this.previewRequestId) return;
        this.creationPreview = preview;
        this.refreshSkillCountValidation();
      },
      error: () => {
        if (requestId !== this.previewRequestId) return;
        this.creationPreview = null;
        this.refreshSkillCountValidation();
      }
    });
  }

  previewOption(kind: OptionKind, id: number): void {
    const options = kind === 'class' ? this.classes : kind === 'ancestry' ? this.races : this.bibliographies;
    const option = options.find(item => Number(item.id) === Number(id));
    if (!option) return;

    const controlName = kind === 'class' ? 'classId' : kind === 'ancestry' ? 'ancestryId' : 'bibliographyId';
    const control = this.choicesForm.get(controlName);
    control?.setValue(this.confirmedOptions[kind]);

    const kindLabel: OptionDialogKind = kind === 'class' ? 'Class' : kind === 'ancestry' ? 'Ancestry' : 'Background';
    const ref = this.dialog.open<OptionDetailDialog, {
      option: Record<string, any>;
      kind: OptionDialogKind;
      primaryAttribute: Attribute | null;
      ancestryFreeBoosts: Attribute[];
      bibliographyAttribute: Attribute | null;
    }, OptionDetailDialogResult>(OptionDetailDialog, {
      width: 'min(560px, calc(100vw - 32px))',
      maxWidth: '560px',
      panelClass: 'option-detail-dialog',
      data: {
        option,
        kind: kindLabel,
        primaryAttribute: kind === 'class' && Number(option.id) === Number(this.confirmedOptions.class)
          ? this.choicesForm.controls.primaryAttribute.value
          : kind === 'class' ? option.primaryAttribute : null,
        ancestryFreeBoosts: kind === 'ancestry' && Number(option.id) === Number(this.confirmedOptions.ancestry)
          ? this.choicesForm.controls.ancestryFreeBoosts.value ?? []
          : [],
        bibliographyAttribute: kind === 'bibliography' && Number(option.id) === Number(this.confirmedOptions.bibliography)
          ? this.choicesForm.controls.bibliographyAttribute.value
          : null
      }
    });

    ref.afterClosed().subscribe(confirmed => {
      if (confirmed) {
        this.confirmedOptions[kind] = option.id;
        control?.setValue(option.id);
        control?.markAsDirty();
        if (kind === 'class') {
          this.choicesForm.controls.primaryAttribute.setValue(confirmed.primaryAttribute);
          this.choicesForm.controls.primaryAttribute.markAsDirty();
        }
        if (kind === 'ancestry') {
          this.choicesForm.controls.ancestryFreeBoosts.setValue(confirmed.ancestryFreeBoosts ?? []);
          this.choicesForm.controls.ancestryFreeBoosts.updateValueAndValidity({ emitEvent: false });
        }
        if (kind === 'bibliography') {
          this.choicesForm.controls.bibliographyAttribute.setValue(confirmed.bibliographyAttribute);
          this.choicesForm.controls.bibliographyAttribute.markAsDirty();
        }
        this.refreshCreationPreview();
      }
    });
  }

  submitCharacter() {
    if (!(this.attributesForm.valid && this.basicInfoForm.valid && this.choicesForm.valid && this.skillsForm.valid)) {
      this.basicInfoForm.markAllAsTouched();
      this.attributesForm.markAllAsTouched();
      this.choicesForm.markAllAsTouched();
      this.skillsForm.markAllAsTouched();
      return;
    }
    if(this.attributesForm.valid && this.basicInfoForm.valid && this.choicesForm.valid && this.skillsForm.valid){
      let attributes: Record<Attribute, number> = {
        [Attribute.STRENGTH]: Number(this.attributesForm.value.strength),
        [Attribute.DEXTERITY]: Number(this.attributesForm.value.dexterity),
        [Attribute.CONSTITUTION]: Number(this.attributesForm.value.constitution),
        [Attribute.INTELLIGENCE]: Number(this.attributesForm.value.intelligence),
        [Attribute.WISDOM]: Number(this.attributesForm.value.wisdom),
        [Attribute.CHARISMA]: Number(this.attributesForm.value.charisma)
      }
      let skills:SkillType[] = this.skillsForm.value.skill!

      let character:Character = new Character(
        String(this.basicInfoForm.value.name),
        Number(this.basicInfoForm.value.level),
        String(this.basicInfoForm.value.backstory),
        Number(this.choicesForm.value.classId),
        Number(this.choicesForm.value.bibliographyId),
        Number(this.choicesForm.value.ancestryId),
        this.choicesForm.value.primaryAttribute!,
        attributes,
        skills,
        this.choicesForm.value.ancestryFreeBoosts ?? [],
        this.choicesForm.value.bibliographyAttribute ?? null
      )

      this.service.create(character).subscribe({
          next: (data:any) => {
            console.log(data)
            this.router.navigate(['/character', data.id])
          },
          error(e){
            console.log(e)
            console.log(character)
            alert(e)
          }
        }
      )
    }
  }
}
