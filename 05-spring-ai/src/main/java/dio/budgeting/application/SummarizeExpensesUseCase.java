package dio.budgeting.application;

import dio.budgeting.application.output.ExpensesSummaryOutput;
import dio.budgeting.application.output.ExpensesSummaryOutput.CategoryTotal;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Nova ferramenta (Tool Calling): responde perguntas como
 * "quanto eu gastei no total?" ou "em que categoria eu mais gastei?".
 */
@Service
public class SummarizeExpensesUseCase {
    private final TransactionRepository transactionRepository;

    public SummarizeExpensesUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "summarize-expenses", description = """
            Gera um resumo de todos os gastos: total geral em reais, quantidade de transações \
            e o total, a quantidade e o percentual de cada categoria, da que mais gastou para a que menos gastou. \
            Use quando a pessoa perguntar quanto gastou no total ou em qual categoria gastou mais.""")
    public ExpensesSummaryOutput execute() {
        List<Transaction> transactions = transactionRepository.findAll();

        long totalInCents = 0;
        Map<Category, long[]> byCategory = new EnumMap<>(Category.class); // [centavos, quantidade]
        for (Transaction transaction : transactions) {
            totalInCents += transaction.getAmount();
            var acc = byCategory.computeIfAbsent(transaction.getCategory(), c -> new long[2]);
            acc[0] += transaction.getAmount();
            acc[1]++;
        }

        List<CategoryTotal> categories = new ArrayList<>();
        for (var entry : byCategory.entrySet()) {
            long cents = entry.getValue()[0];
            categories.add(new CategoryTotal(
                    entry.getKey().name(),
                    toReais(cents),
                    entry.getValue()[1],
                    percentage(cents, totalInCents)));
        }
        categories.sort(Comparator.comparingDouble(CategoryTotal::total).reversed()
                .thenComparing(CategoryTotal::category));

        return new ExpensesSummaryOutput(toReais(totalInCents), transactions.size(), List.copyOf(categories));
    }

    private static double toReais(long cents) {
        return BigDecimal.valueOf(cents).movePointLeft(2).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private static double percentage(long part, long total) {
        if (total == 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(part * 100.0 / total).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
