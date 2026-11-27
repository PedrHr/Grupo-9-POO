package Service;

import Model.Conta;
import Repository.ContaRepository;
import Repository.RepositoryException;

import java.util.Objects;

/** Coordena depósitos e saques, aplicando a regra da entidade e salvando o novo estado. */
public class MovimentacaoContaService {

    private final ContaRepository contaRepository;

    /**
     * Inicializa o serviço com o repositório que persistirá os estados resultantes das movimentações.
     * @param contaRepository repositório para persistência e consulta das contas
     * @throws NullPointerException se um argumento obrigatório for nulo
     */
    public MovimentacaoContaService(ContaRepository contaRepository) {
        this.contaRepository = Objects.requireNonNull(
                contaRepository, "O repositório de contas é obrigatório.");
    }

    /**
     * Realiza um depósito e persiste o saldo resultante.
     *
     * @param conta conta que receberá o depósito
     * @param valor valor a depositar
     * @return mensagem de sucesso ou de validação da regra de domínio
     * @throws NullPointerException se a conta for nula
     * @throws RepositoryException se não for possível salvar a movimentação
     */
    public String depositar(Conta conta, double valor) {
        Objects.requireNonNull(conta, "A conta é obrigatória para realizar um depósito.");

        Conta.Estado estadoAnterior = conta.capturarEstado();
        String resultado = conta.depositarValor(valor);
        return persistirSeValida(conta, estadoAnterior, resultado, Conta.MENSAGEM_DEPOSITO_SUCESSO);
    }

    /**
     * Realiza um saque e persiste o saldo resultante.
     *
     * @param conta conta de onde será retirado o valor
     * @param valor valor a sacar
     * @return mensagem de sucesso ou de validação da regra de domínio
     * @throws NullPointerException se a conta for nula
     * @throws RepositoryException se não for possível salvar a movimentação
     */
    public String sacar(Conta conta, double valor) {
        Objects.requireNonNull(conta, "A conta é obrigatória para realizar um saque.");

        Conta.Estado estadoAnterior = conta.capturarEstado();
        String resultado = conta.sacarValor(valor);
        return persistirSeValida(conta, estadoAnterior, resultado, Conta.MENSAGEM_SAQUE_SUCESSO);
    }

    private String persistirSeValida(
            Conta conta,
            Conta.Estado estadoAnterior,
            String resultado,
            String mensagemSucesso
    ) {
        if (!mensagemSucesso.equals(resultado)) {
            return resultado;
        }

        try {
            contaRepository.atualizarConta(conta);
            return resultado;
        } catch (RuntimeException erroPersistencia) {
            if (erroPersistencia instanceof RepositoryException erroRepositorio
                    && erroRepositorio.isResultadoIndeterminado()) {
                // O banco pode ter aplicado a alteração; não reverta apenas a cópia em memória.
                throw erroPersistencia;
            }

            try {
                conta.restaurarEstado(estadoAnterior);
            } catch (RuntimeException erroRestauracao) {
                erroPersistencia.addSuppressed(erroRestauracao);
            }
            throw erroPersistencia;
        }
    }
}
