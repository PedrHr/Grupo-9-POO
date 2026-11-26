package Service;

import Model.Conta;
import Repository.ContaRepository;

import java.util.Objects;

/**
 * Caso de uso para depósitos e saques. Executa a regra de domínio e solicita
 * ao repositório a persistência do estado resultante, sem depender da interface.
 */
public class MovimentacaoContaService {

    private final ContaRepository contaRepository;

    public MovimentacaoContaService(ContaRepository contaRepository) {
        this.contaRepository = Objects.requireNonNull(contaRepository, "O repositório de contas é obrigatório.");
    }

    public String depositar(Conta conta, double valor) {
        if (conta == null) {
            return "Não foi possível realizar o depósito: conta não informada.";
        }

        String resultadoDominio = conta.depositarValor(valor);
        if (!Conta.MENSAGEM_DEPOSITO_SUCESSO.equals(resultadoDominio)) {
            return resultadoDominio;
        }

        return contaRepository.inserirDeposito(conta);
    }

    public String sacar(Conta conta, double valor) {
        if (conta == null) {
            return "Não foi possível realizar o saque: conta não informada.";
        }

        String resultadoDominio = conta.sacarValor(valor);
        if (!Conta.MENSAGEM_SAQUE_SUCESSO.equals(resultadoDominio)) {
            return resultadoDominio;
        }

        return contaRepository.sacarValor(conta);
    }
}
