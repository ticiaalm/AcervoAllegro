import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, switchMap } from 'rxjs';

import { Pedido } from '../model/pedido';
import { AuthService } from './auth';

@Injectable({
    providedIn: 'root'
})
export class PedidoService {

    private http = inject(HttpClient);
    private authService = inject(AuthService);

    private url = 'http://localhost:8080/pedidos';

    finalizarCompra(): Observable<Pedido> {

        return this.authService.obterCsrf().pipe(

            switchMap(csrf =>

                this.http.post<Pedido>(
                    this.url,
                    {},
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

    listar(): Observable<Pedido[]> {

        return this.http.get<Pedido[]>(
            this.url,
            { withCredentials: true }
        );
    }

    buscarPorId(id: number): Observable<Pedido> {

        return this.http.get<Pedido>(
            `${this.url}/${id}`,
            { withCredentials: true }
        );
    }
}