import { Component, inject, PLATFORM_ID, DestroyRef, ChangeDetectorRef } from '@angular/core';
import { RouterLink, RouterOutlet, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { AuthService, ClienteAutenticado } from './services/auth';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Component({
    selector: 'app-root',
    imports: [
        RouterLink,
        RouterOutlet,
        FormsModule,
        CommonModule
    ],
    templateUrl: './app.html',
    styleUrl: './app.css'
})
export class App {

    termoBusca: string = '';

    cliente: ClienteAutenticado | null = null;

    private platformId = inject(PLATFORM_ID);
    private destroyRef = inject(DestroyRef);

    constructor(
        private router: Router,
        private authService: AuthService,
        private cdr: ChangeDetectorRef
    ) {}

    ngOnInit(): void {

        if (!isPlatformBrowser(this.platformId)) {
            return;
        }

        this.authService.cliente$
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(cliente => {
                this.cliente = cliente;
                this.cdr.markForCheck();
            });

        this.authService.consultarCliente().subscribe({

            error: () => {
                this.authService.limparCliente();
            }

        });
    }

    buscarProduto(): void {

        const termo = this.termoBusca.trim();

        this.router.navigate(['/vitrine'], {
            queryParams: {
                busca: termo
            }
        });
    }

    sair(): void {

        this.authService.logout().subscribe({

            next: () => {
                this.router.navigate(['/login']);
            },

            error: () => {
                alert('Não foi possível encerrar a sessão.');
            }

        });
    }
}