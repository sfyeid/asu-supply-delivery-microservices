package ru.asu.supplier;

import org.junit.jupiter.api.Test;
import ru.asu.supplier.model.SupplierProduct;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class SupplierProductPolicyTest {
    @Test
    void availableStockMustCoverRequestedQuantity() {
        SupplierProduct product = new SupplierProduct("ООО Вектор", "Клавиатура",
                new BigDecimal("2500.00"), 5);
        assertTrue(product.isAvailable(5));
        assertTrue(product.isAvailable(3));
        assertFalse(product.isAvailable(6));
        assertFalse(product.isAvailable(0));
        assertFalse(product.isAvailable(-1));
    }
}
