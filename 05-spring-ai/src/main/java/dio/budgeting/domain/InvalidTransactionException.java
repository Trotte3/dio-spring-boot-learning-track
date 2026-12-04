package dio.budgeting.domain;

/**
 * Lançada quando os dados de uma transação não passam nas validações de negócio
 * (por exemplo: valor zerado/negativo, descrição vazia ou categoria ausente).
 */
public class InvalidTransactionException extends RuntimeException {
    public InvalidTransactionException(String message) {
        super(message);
    }
}
