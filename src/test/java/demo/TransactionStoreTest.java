package demo;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransactionStoreTest {

    @Test
    void addsValidTransaction() {
        TransactionStore store = new TransactionStore();
        store.add("Groceries", 45.20);
        assertEquals(3, store.all().size());
    }

    @Test
    void rejectsNegativeAmount() {
        TransactionStore store = new TransactionStore();
        assertThrows(IllegalArgumentException.class, () -> store.add("Refund", -10));
    }
}