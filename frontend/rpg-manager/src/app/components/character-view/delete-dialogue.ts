import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import {
  MAT_DIALOG_DATA,
  MatDialogActions,
  MatDialogClose,
  MatDialogContent,
  MatDialogRef,
  MatDialogTitle,
} from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { CharacterService } from '../../services/character-service';

interface DeleteDialogueData {
  characterId: string | null;
}

@Component({
  selector: 'delete-dialogue',
  templateUrl: './delete-dialogue.html',
  imports: [MatButtonModule, MatDialogActions, MatDialogClose, MatDialogTitle, MatDialogContent],
})
export class DeleteDialogue {
  private readonly dialogRef = inject(MatDialogRef<DeleteDialogue>);
  private readonly router = inject(Router);
  private readonly service = inject(CharacterService);
  private readonly data = inject(MAT_DIALOG_DATA) as DeleteDialogueData;

  deleteCharacter(): void {
    const characterId = this.data.characterId;
    if (!characterId) return;

    this.service.delete(characterId).subscribe({
      next: () => {
        this.dialogRef.close();
        this.router.navigate(['/']);
      },
      error: error => alert('Could not delete character: ' + error),
    });
  }
}
