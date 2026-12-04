package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.InvalidTransactionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistTransactionUseCaseTest {
    private InMemoryTransactionRepository repository;
    private PersistTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        useCase = new PersistTransactionUseCase(repository);
    }

    @Test
    @DisplayName("Salva uma transação válida e converte centavos para reais")
    void savesValidTransaction() {
        var output = useCase.execute(new PersistTransactionInput("  Mercado  ", 15_050, Category.GROCERIES));

        assertEquals("Mercado", output.description());
        assertEquals("GROCERIES", output.category());
        assertEquals(150.50, output.value());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    @DisplayName("Recusa valor zero ou negativo")
    void rejectsNonPositiveAmount() {
        var zero = assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(new PersistTransactionInput("Farmácia", 0, Category.PHARMA)));
        assertTrue(zero.getMessage().contains("maior que zero"));

        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(new PersistTransactionInput("Farmácia", -100, Category.PHARMA)));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    @DisplayName("Recusa descrição vazia, categoria ausente e valor acima do limite")
    void rejectsInvalidData() {
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(new PersistTransactionInput("   ", 1_000, Category.AUTO)));
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(new PersistTransactionInput("Oficina", 1_000, null)));
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(new PersistTransactionInput("Carro novo", PersistTransactionUseCase.MAX_AMOUNT_IN_CENTS + 1, Category.AUTO)));
        assertTrue(repository.findAll().isEmpty());
    }
}
