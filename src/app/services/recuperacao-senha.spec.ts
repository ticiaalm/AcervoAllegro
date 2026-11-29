import { TestBed } from '@angular/core/testing';
import { RecuperacaoSenha } from './recuperacao-senha';

describe('RecuperacaoSenha', () => {
  let service: RecuperacaoSenha;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(RecuperacaoSenha);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
