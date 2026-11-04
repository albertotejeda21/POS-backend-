package com.example.pos.cash;

import com.example.pos.TestcontainersConfiguration;
import com.example.pos.common.ConflictException;
import com.example.pos.product.*;
import com.example.pos.sale.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class ShiftServiceTest {

    @Autowired ShiftService shiftService;
    @Autowired SaleService saleService;
    @Autowired ProductService productService;

    @BeforeEach
    void closeAnyOpenShift() {
        try {
            shiftService.close(new CloseShiftRequest(0));
        } catch (ConflictException ignored) { }
    }

    private ProductResponse newProduct(long price, TaxType tax) {
        String barcode = UUID.randomUUID().toString().substring(0, 13);
        return productService.create(new ProductRequest(barcode, "Producto " + barcode, price, tax));
    }

    @Test
    void corteCuadraConVentasYCancelaciones() {
        shiftService.open(new OpenShiftRequest(10000));
        ProductResponse a = newProduct(1800, TaxType.IVA_16);
        ProductResponse b = newProduct(1000, TaxType.IVA_0);

        saleService.create(new SaleRequest(UUID.randomUUID(), List.of(new SaleItemRequest(a.id(), 2))));   // 3600
        SaleResponse venta2 = saleService.create(
                new SaleRequest(UUID.randomUUID(), List.of(new SaleItemRequest(b.id(), 1))));              // 1000
        saleService.cancel(venta2.id(), new CancelRequest("error de captura"));

        ShiftResponse corte = shiftService.close(new CloseShiftRequest(13600));

        assertEquals(1, corte.salesCount());
        assertEquals(3600, corte.salesTotalCents());
        assertEquals(1, corte.cancelledCount());
        assertEquals(13600, corte.expectedCents());
        assertEquals(0, corte.differenceCents());
    }

    @Test
    void noSePuedeVenderSinTurnoAbierto() {
        ProductResponse p = newProduct(1800, TaxType.IVA_16);
        assertThrows(ConflictException.class, () -> saleService.create(
                new SaleRequest(UUID.randomUUID(), List.of(new SaleItemRequest(p.id(), 1)))));
    }
}