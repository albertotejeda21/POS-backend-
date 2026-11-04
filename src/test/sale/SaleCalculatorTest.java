package com.example.pos.sale;

import com.example.pos.product.TaxType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SaleCalculatorTest {

    @ParameterizedTest
    @CsvSource({
        // precio, cantidad, tipo, subtotal, iva, total
        "11600, 1, IVA_16, 10000, 1600, 11600",
        "1800,  1, IVA_16, 1552,  248,  1800",
        "1800,  1, IVA_0,  1800,  0,    1800",
        "1800,  1, EXENTO, 1800,  0,    1800",
        "99,    1, IVA_16, 85,    14,   99",
        "1999,  3, IVA_16, 5170,  827,  5997"
    })
    void calculaUnaLinea(long price, int qty, TaxType tax, long sub, long iva, long total) {
        LineTotals r = SaleCalculator.calculateLine(new LineInput(price, qty, tax));
        assertEquals(sub, r.subtotalCents());
        assertEquals(iva, r.taxCents());
        assertEquals(total, r.totalCents());
    }


@Test
void tresLineasMezcladasConRedondeo() {
    SaleTotals t = SaleCalculator.calculate(List.of(
            new LineInput(1999, 3, TaxType.IVA_16),
            new LineInput(250, 4, TaxType.IVA_0),
            new LineInput(333, 2, TaxType.EXENTO)));
    assertEquals(6836, t.subtotalCents());
    assertEquals(827, t.taxCents());
    assertEquals(7663, t.totalCents());
    assertEquals(3, t.lines().size());
}


    @Test
    void mezclaDeTasasSumaCorrecto() {
        SaleTotals t = SaleCalculator.calculate(List.of(
                new LineInput(11600, 1, TaxType.IVA_16),
                new LineInput(500, 2, TaxType.IVA_0),
                new LineInput(300, 1, TaxType.EXENTO)));
        assertEquals(10000 + 1000 + 300, t.subtotalCents());
        assertEquals(1600, t.taxCents());
        assertEquals(11600 + 1000 + 300, t.totalCents());
        assertEquals(t.totalCents(), t.subtotalCents() + t.taxCents());
    }


    @Test
void redondeaPorLineaNoSobreElTotal() {
    SaleTotals t = SaleCalculator.calculate(List.of(
            new LineInput(99, 1, TaxType.IVA_16),
            new LineInput(99, 1, TaxType.IVA_16)));
    assertEquals(170, t.subtotalCents());
    assertEquals(28, t.taxCents());
    assertEquals(198, t.totalCents());
}

    @Test
    void ventaVaciaFalla() {
        assertThrows(IllegalArgumentException.class, () -> SaleCalculator.calculate(List.of()));
    }

    @Test
    void cantidadCeroFalla() {
        assertThrows(IllegalArgumentException.class,
                () -> SaleCalculator.calculateLine(new LineInput(100, 0, TaxType.IVA_16)));
    }
@Autowired ShiftService shiftService;

@BeforeEach
void ensureOpenShift() {
    try {
        shiftService.current();
    } catch (NotFoundException e) {
        shiftService.open(new OpenShiftRequest(0));
    }
}


@Test
void cancelarDevuelveInventarioYEsIdempotente() {
    ProductResponse p = newProduct(1800, TaxType.IVA_16);
    inventoryService.register(new MovementRequest(p.id(), MovementType.INITIAL, 10, "inicial"));
    SaleResponse sale = saleService.create(
            new SaleRequest(UUID.randomUUID(), List.of(new SaleItemRequest(p.id(), 3))));
    assertEquals(7, inventoryService.stock(p.id()).stock());

    saleService.cancel(sale.id(), new CancelRequest("prueba"));
    saleService.cancel(sale.id(), new CancelRequest("prueba"));   // segunda vez

    assertEquals(10, inventoryService.stock(p.id()).stock());
    assertEquals(SaleStatus.CANCELLED, saleService.get(sale.id()).status());
}



}

