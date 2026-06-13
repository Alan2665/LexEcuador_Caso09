import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ProcesoService {
  api = 'http://localhost:8081';

  constructor(private http: HttpClient) {}

  procesosCliente(id: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.api}/procesos/cliente/${id}`);
  }

  procesosAbogado(id: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.api}/procesos/abogado/${id}`);
  }

  actuaciones(id: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.api}/actuaciones/proceso/${id}`);
  }
}
