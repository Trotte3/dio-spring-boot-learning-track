package dio.budgeting.application.output;

import dio.budgeting.domain.Transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record TransactionOutput(String id, String description, String category, double value) {
    public static TransactionOutput from(Transaction transaction) {
        return new TransactionOutput(
                transaction.getId().uuid().toString(),
                transaction.getDescription(),
                transaction.getCategory().name(),
                // o valor é persistido em centavos; aqui é convertido para reais (ex.: 15050 -> 150.50)
                BigDecimal.valueOf(transaction.getAmount()).movePointLeft(2).setScale(2, RoundingMode.HALF_UP).doubleValue());
    }
}
