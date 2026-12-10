import { ChangeDetectorRef, Component, inject, OnInit } from '@angular/core';
import { CharacterService } from '../../services/character-service';
import { MatButtonModule } from '@angular/material/button';
import {MatCardModule} from '@angular/material/card';
import { Router } from '@angular/router';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
        MatButtonModule,
        MatCardModule,
        MatProgressSpinnerModule
  ],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home implements OnInit{
   private cdr = inject(ChangeDetectorRef);
   private router = inject(Router);
   characterService = inject(CharacterService)
   characters: any[] = [];
   readonly pageSize = 15;
   pageIndex = 0;
   hasNextPage = false;
   loadError = false;
   loadingCharacters = true;
  ngOnInit(): void {
    this.cdr.detectChanges();
    this.listCharacters();
  }

  listCharacters(): void {
    this.loadingCharacters = true;
    this.loadError = false;
    this.characterService.list(this.pageIndex, this.pageSize).subscribe({
      next: (data) => {
        this.characters = data;
        if (data.length < this.pageSize) {
          this.hasNextPage = false;
          this.loadingCharacters = false;
          this.cdr.detectChanges();
          return;
        }

        this.characterService.list(this.pageIndex + 1, this.pageSize).subscribe({
          next: (nextPage) => {
            this.hasNextPage = nextPage.length > 0;
            this.loadingCharacters = false;
            this.cdr.detectChanges();
          },
          error: (err) => {
            console.log(err);
            this.hasNextPage = false;
            this.loadingCharacters = false;
            this.loadError = true;
            this.cdr.detectChanges();
          }
        });
      },
      error:(err) =>{
        console.log(err)
        this.loadingCharacters = false;
        this.loadError = true;
        this.cdr.detectChanges();
      }
    });
  }
  changePage(pageIndex: number): void {
    if (pageIndex < 0 || (pageIndex > this.pageIndex && !this.hasNextPage)) return;
    this.pageIndex = pageIndex;
    this.listCharacters();
  }
  retry(): void { this.listCharacters(); }
  createCharacter(): void{
    this.router.navigate(["new-character"])
  }
  getFullCharacter(id:any): void{
    this.router.navigate(["character",id])
  }
}
