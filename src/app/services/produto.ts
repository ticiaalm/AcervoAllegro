import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Produto } from '../model/produto';

@Injectable({
    providedIn: 'root'
})
export class ProdutoService {

    private http = inject(HttpClient);

    private url = 'http://localhost:8080/produtos';

    listar(): Observable<Produto[]> {
        return this.http.get<Produto[]>(this.url);
    }

    buscarPorCodigo(codigo: number): Observable<Produto> {
        return this.http.get<Produto>(`${this.url}/${codigo}`);
    }

    pesquisar(termo: string): Observable<Produto[]> {
        return this.http.get<Produto[]>(this.url, {
            params: { busca: termo }
        });
    }

    listarPromocoes(): Observable<Produto[]> {
        return this.http.get<Produto[]>(`${this.url}/promocoes`);
    }
}