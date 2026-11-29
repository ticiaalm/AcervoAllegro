import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

import {
    Observable,
    BehaviorSubject,
    switchMap,
    tap
} from 'rxjs';

export interface ClienteAutenticado {
    id: number;
    nome: string;
    email: string;
}

interface CsrfResponse {
    token: string;
    headerName: string;
}

@Injectable({
    providedIn: 'root'
})
export class AuthService {

    private http = inject(HttpClient);

    private url = 'http://localhost:8080/auth';

    private clienteSubject =
        new BehaviorSubject<ClienteAutenticado | null>(null);

    cliente$ = this.clienteSubject.asObservable();

    obterCsrf(): Observable<CsrfResponse> {

        return this.http.get<CsrfResponse>(
            `${this.url}/csrf`,
            { withCredentials: true }
        );
    }

    login(
        email: string,
        senha: string
    ): Observable<ClienteAutenticado> {

        return this.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.post<ClienteAutenticado>(
                    `${this.url}/login`,
                    { email, senha },
                    {
                        withCredentials: true,
                        headers: {
                            [csrf.headerName]: csrf.token
                        }
                    }
                )

            ),

            tap(cliente => {
                this.clienteSubject.next(cliente);
            })

        );
    }

    consultarCliente(): Observable<ClienteAutenticado> {

        return this.http.get<ClienteAutenticado>(
            `${this.url}/me`,
            { withCredentials: true }
        ).pipe(
            tap(cliente => {
                this.clienteSubject.next(cliente);
            })
        );
    }

    logout(): Observable<void> {

        return this.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.post<void>(
                    `${this.url}/logout`,
                    {},
                    {
                        withCredentials: true,
                        headers: {
                            [csrf.headerName]: csrf.token
                        }
                    }
                )

            ),

            tap(() => {
                this.clienteSubject.next(null);
            })

        );
    }

    limparCliente(): void {
        this.clienteSubject.next(null);
    }
}