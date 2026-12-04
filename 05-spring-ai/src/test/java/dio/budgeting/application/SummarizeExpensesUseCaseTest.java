package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SummarizeExpensesUseCaseTest {
    private InMemoryTransactionRepository repository;
    private SummarizeExpensesUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        useCase = new SummarizeExpensesUseCase(repository);
    }

    @Test
    @DisplayName("Resumo vazio quando não há transações")
    void emptySummary() {
        var summary = useCase.execute();

        assertEquals(0.0, summary.total());
        assertEquals(0, summary.quantity());
        assertTrue(summary.categories().isEmpty());
    }

    @Test
    @DisplayName("Soma por categoria, ordena do maior gasto para o menor e calcula o percentual")
    void summarizesByCategory() {
        repository.save(new Transaction("Mercado", 10_000, Category.GROCERIES));
        repository.save(new Transaction("Feira", 5_000, Category.GROCERIES));
        repository.save(new Transaction("Remédio", 2_500, Category.PHARMA));
        repository.save(new Transaction("Gasolina", 7_500, Category.AUTO));

        var summary = useCase.execute();

        assertEquals(250.00, summary.total());
        assertEquals(4, summary.quantity());
        assertEquals(3, summary.categories().size());

        var first = summary.categories().get(0);
        assertEquals("GROCERIES", first.category());
        assertEquals(150.00, first.total());
        assertEquals(2, first.quantity());
        assertEquals(60.0, first.percentage());

        assertEquals("AUTO", summary.categories().get(1).category());
        assertEquals(30.0, summary.categories().get(1).percentage());
        assertEquals("PHARMA", summary.categories().get(2).category());
        assertEquals(10.0, summary.categories().get(2).percentage());
    }
}
