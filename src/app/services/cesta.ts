import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, switchMap } from 'rxjs';

import { ItemCesta } from '../model/item-cesta';
import { AuthService } from './auth';

export interface CestaResponse {
    itens: ItemCesta[];
    total: number;
}

@Injectable({
    providedIn: 'root'
})
export class CestaService {

    private http = inject(HttpClient);
    private authService = inject(AuthService);

    private url = 'http://localhost:8080/cesta';

    listar(): Observable<CestaResponse> {

        return this.http.get<CestaResponse>(
            this.url,
            { withCredentials: true }
        );
    }

    adicionar(
        codigo: number,
        quantidade: number = 1
    ): Observable<CestaResponse> {

        return this.authService.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.post<CestaResponse>(
                    `${this.url}/itens`,
                    { codigo, quantidade },
                    {
                        withCredentials: true,
                        headers: {
                            [csrf.headerName]: csrf.token
                        }
                    }
                )

            )
        );
    }

    atualizar(
        id: number,
        quantidade: number
    ): Observable<CestaResponse> {

        return this.authService.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.put<CestaResponse>(
                    `${this.url}/itens/${id}`,
                    { quantidade },
                    {
                        withCredentials: true,
                        headers: {
                            [csrf.headerName]: csrf.token
                        }
                    }
                )

            )
        );
    }

    remover(id: number): Observable<CestaResponse> {

        return this.authService.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.delete<CestaResponse>(
                    `${this.url}/itens/${id}`,
                    {
                        withCredentials: true,
                        headers: {
                            [csrf.headerName]: csrf.token
                        }
                    }
                )

            )
        );
    }

    limpar(): Observable<CestaResponse> {

        return this.authService.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.delete<CestaResponse>(
                    `${this.url}/itens`,
                    {
                        withCredentials: true,
                        headers: {
                            [csrf.headerName]: csrf.token
                        }
                    }
                )

            )
        );
    }
}