import { HttpClient } from '@angular/common/http';
import { Injectable , inject} from '@angular/core';
import { Observable } from 'rxjs';
import { Attribute } from '../models/Attributes';

@Injectable({
  providedIn: 'root',
})
export class CharacterService {
  http = inject(HttpClient);
  private readonly character_url = "http://localhost:8080/api/character"
  private readonly search_options = "http://localhost:8080/api/options"
  
  list(page = 0, size = 15):Observable<any[]>{
    return this.http.get<any[]>(`${this.character_url}/all`, { params: { page, size } })
  }
  
  listClasses():Observable<any>{
    return this.http.get(`${this.search_options}/classes`)
  }

  listRaces():Observable<any>{
    return this.http.get(`${this.search_options}/ancestries`)
  }
  
  listBibliographies():Observable<any>{
    return this.http.get(`${this.search_options}/bibliographies`)
  }

  previewCreation(requestBody: any): Observable<{ extraSkillsAvailable: number }> {
    return this.http.post<{ extraSkillsAvailable: number }>(`${this.character_url}/creation-preview`, requestBody)
  }
  
  findById(characterId:string):Observable<any>{ 
    return this.http.get(`${this.character_url}/get/${characterId}`)
  }  
  
  create(requestBody:any):Observable<any>{
    return this.http.post(`${this.character_url}/save`, requestBody)
  }
  armourCatalog(characterId: string): Observable<any[]> {
    return this.http.get<any[]>(`${this.character_url}/${characterId}/armour/catalog`)
  }
  buyArmour(characterId: string, armourId: string): Observable<any> {
    return this.http.post(`${this.character_url}/${characterId}/armour/purchase`, { armourId })
  }
  equipArmour(characterId: string, inventoryIndex: number): Observable<any> {
    return this.http.post(`${this.character_url}/${characterId}/armour/equip`, { inventoryIndex })
  }
  unequipArmour(characterId: string): Observable<any> {
    return this.http.post(`${this.character_url}/${characterId}/armour/unequip`, {})
  }
  removeArmour(characterId: string, inventoryIndex: number): Observable<any> {
    return this.http.post(`${this.character_url}/${characterId}/armour/remove`, { inventoryIndex })
  }
  removeInventoryItem(characterId: string, inventoryIndex: number): Observable<any> {
    return this.http.post(`${this.character_url}/${characterId}/inventory/items/remove`, { inventoryIndex })
  }
  addInventoryItem(characterId: string, item: { name: string; bulk: number }): Observable<any> {
    return this.http.post(`${this.character_url}/${characterId}/inventory/items`, item)
  }
  update(characterId: string, requestBody: any): Observable<any> {
    return this.http.put(`${this.character_url}/update/${characterId}`, requestBody)
  }
  generateModifiers(attributes:Record<Attribute,Number>){
    return this.http.post(`${this.character_url}/modifiers`,attributes)
  }
  delete(id:string){
    return this.http.delete(`${this.character_url}/delete/${id}`)
  }
}
