export interface ItemPedido {

    codigo: number;
    nome: string;
    quantidade: number;
    valorUnitario: number;
    valorTotal: number;

}

export interface Pedido {

    id: number;
    data: string;
    status: string;
    total: number;
    itens: ItemPedido[];

}