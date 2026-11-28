import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cliente } from '../model/cliente';

@Injectable({
    providedIn: 'root'
})
export class ClienteService {

    private http = inject(HttpClient);

    private url = 'http://localhost:8080/clientes';

    cadastrar(cliente: Cliente): Observable<{ mensagem: string }> {

        const dados = {
            nome: cliente.nome.trim(),
            email: cliente.email.trim(),
            senha: cliente.senha,
            cpf: cliente.cpf.replace(/\D/g, ''),
            telefone: cliente.telefone.replace(/\D/g, '')
        };

        return this.http.post<{ mensagem: string }>(
            this.url,
            dados
        );
    }
}