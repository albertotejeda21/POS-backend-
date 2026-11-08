package com.example.pos.cash;

import com.example.pos.TestcontainersConfiguration;
import com.example.pos.common.ConflictException;
import com.example.pos.product.*;
import com.example.pos.register.*;
import com.example.pos.sale.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ShiftServiceTest {

    @Autowired ShiftService shiftService;
    @Autowired SaleService saleService;
    @Autowired ProductService productService;
    @Autowired RegisterService registerService;

    private UUID newRegister() {
        String code = "S" + UUID.randomUUID().toString().substring(0, 8);
        return registerService.create(new RegisterRequest(code, "Caja " + code)).id();
    }

    private ProductResponse newProduct(long price, TaxType tax) {
        String barcode = UUID.randomUUID().toString().substring(0, 13);
        return productService.create(new ProductRequest(barcode, "Producto " + barcode, price, tax));
    }

    @Test
    void corteCuadraConVentasYCancelaciones() {
        UUID reg = newRegister();
        shiftService.open(new OpenShiftRequest(reg, 10000));
        ProductResponse a = newProduct(1800, TaxType.IVA_16);
        ProductResponse b = newProduct(1000, TaxType.IVA_0);

        saleService.create(new SaleRequest(UUID.randomUUID(), reg,
                List.of(new SaleItemRequest(a.id(), 2))));                         // 3600
        SaleResponse venta2 = saleService.create(new SaleRequest(UUID.randomUUID(), reg,
                List.of(new SaleItemRequest(b.id(), 1))));                         // 1000
        saleService.cancel(venta2.id(), new CancelRequest("error de captura"));

        ShiftResponse corte = shiftService.close(new CloseShiftRequest(reg, 13600));

        assertEquals(1, corte.salesCount());
        assertEquals(3600, corte.salesTotalCents());
        assertEquals(1, corte.cancelledCount());
        assertEquals(13600, corte.expectedCents());
        assertEquals(0, corte.differenceCents());
    }

    @Test
    void cadaCajaTieneSuPropioTurno() {
        UUID a = newRegister();
        UUID b = newRegister();

        shiftService.open(new OpenShiftRequest(a, 0));
        shiftService.open(new OpenShiftRequest(b, 0));          // otra caja: sí se puede
        assertThrows(ConflictException.class,
                () -> shiftService.open(new OpenShiftRequest(a, 0)));   // misma caja: no

        shiftService.close(new CloseShiftRequest(a, 0));
        assertEquals(ShiftStatus.OPEN, shiftService.current(b).status());
    }

    @Test
    void noSePuedeCerrarUnaCajaSinTurno() {
        UUID reg = newRegister();
        assertThrows(ConflictException.class,
                () -> shiftService.close(new CloseShiftRequest(reg, 0)));
    }
}