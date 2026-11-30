import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, switchMap } from 'rxjs';

import { AuthService } from './auth';

interface TokenResponse {
    token: string;
}

interface MensagemResponse {
    mensagem: string;
}

@Injectable({
    providedIn: 'root'
})
export class RecuperacaoSenhaService {

    private http = inject(HttpClient);
    private authService = inject(AuthService);

    private url = 'http://localhost:8080/auth';

    recuperarSenha(email: string): Observable<TokenResponse> {

        return this.authService.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.post<TokenResponse>(
                    `${this.url}/esqueci-senha`,
                    { email },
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

    redefinirSenha(
        token: string,
        novaSenha: string
    ): Observable<MensagemResponse> {

        return this.authService.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.post<MensagemResponse>(
                    `${this.url}/redefinir-senha`,
                    { token, novaSenha },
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