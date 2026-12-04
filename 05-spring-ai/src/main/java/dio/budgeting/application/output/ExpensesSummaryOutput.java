package dio.budgeting.application.output;

import java.util.List;

/**
 * Resumo dos gastos: total geral, quantidade de transações e o detalhamento por categoria.
 * Valores em reais (com duas casas decimais).
 */
public record ExpensesSummaryOutput(double total, long quantity, List<CategoryTotal> categories) {

    public record CategoryTotal(String category, double total, long quantity, double percentage) {
    }
}
