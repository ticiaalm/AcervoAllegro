import { Produto } from "./produto";

export class ItemCesta {

    id: number = 0;
    produto: Produto = new Produto();
    quantidade: number = 1;
    valorUnitario: number = 0;
    valorTotal: number = 0;

    constructor(p: Produto) {

        this.produto = p;

        this.valorUnitario = p.valorPromo > 0
            ? p.valorPromo
            : p.valor;

        this.valorTotal = this.valorUnitario;
    }
}