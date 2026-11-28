import { Component, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Cliente } from '../model/cliente';
import { CommonModule } from '@angular/common';
import { ClienteService } from '../services/cliente';
import { Router } from '@angular/router';

@Component({
    imports: [FormsModule, CommonModule],
    selector: 'app-cadastro',
    styleUrl: './cadastro.css',
    templateUrl: './cadastro.html',
})
export class Cadastro {

    cliente: Cliente = new Cliente();

    carregando: boolean = false;
    mensagem: string = '';

    constructor(
        private clienteService: ClienteService,
        private router: Router,
        private cdr: ChangeDetectorRef
    ) {}

    formatarCPF() {

        let cpf = this.cliente.cpf.replace(/\D/g, '');

        if (cpf.length > 3) {
            cpf = cpf.replace(/^(\d{3})(\d)/, '$1.$2');
        }

        if (cpf.length > 7) {
            cpf = cpf.replace(
                /^(\d{3})\.(\d{3})(\d)/,
                '$1.$2.$3'
            );
        }

        if (cpf.length > 11) {
            cpf = cpf.replace(
                /^(\d{3})\.(\d{3})\.(\d{3})(\d)/,
                '$1.$2.$3-$4'
            );
        }

        this.cliente.cpf = cpf;
    }

    formatarTelefone() {

        let telefone = this.cliente.telefone.replace(/\D/g, '');

        if (telefone.length > 2) {
            telefone = telefone.replace(
                /^(\d{2})(\d)/,
                '($1) $2'
            );
        }

        if (telefone.length > 10) {
            telefone = telefone.replace(
                /^(\(\d{2}\) \d{5})(\d)/,
                '$1-$2'
            );
        }

        this.cliente.telefone = telefone;
    }

    cadastrar() {

        if (this.carregando) {
            return;
        }

        this.mensagem = '';

        if (
            this.cliente.nome.trim() === '' ||
            this.cliente.email.trim() === '' ||
            this.cliente.senha.trim() === '' ||
            this.cliente.confirmarSenha.trim() === '' ||
            this.cliente.cpf.trim() === '' ||
            this.cliente.telefone.trim() === ''
        ) {
            this.mensagem = "Preencha todos os campos!";
            return;
        }

        if (this.cliente.senha.length < 8) {
            this.mensagem =
                "A senha deve ter pelo menos 8 caracteres.";
            return;
        }

        if (this.cliente.senha !== this.cliente.confirmarSenha) {
            this.mensagem = "As senhas não são iguais!";
            return;
        }

        this.carregando = true;

        this.clienteService.cadastrar(this.cliente).subscribe({

            next: (resposta) => {

                this.carregando = false;

                alert(resposta.mensagem);

                this.cliente = new Cliente();

                this.router.navigate(['/login']);
            },

            error: (erro) => {

                this.carregando = false;

                this.mensagem = erro.error?.mensagem
                    || "Não foi possível realizar o cadastro.";

                this.cdr.markForCheck();
            }

        });
    }
}