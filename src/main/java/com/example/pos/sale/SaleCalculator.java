package com.example.pos.sale;

import com.example.pos.product.TaxType;
import java.util.ArrayList;
import java.util.List;

public final class SaleCalculator {

    private SaleCalculator() {}

    public static LineTotals calculateLine(LineImput in) {
        if (in.quantity() <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        if (in.unitPriceCents() < 0) throw new IllegalArgumentException("El precio no puede ser negativo");

        long total = Math.multiplyExact(in.unitPriceCents(), (long) in.quantity());
        long tax = switch (in.taxType()) {
            case IVA_16 -> total - divideRoundHalfUp(total * 100, 116);
            case IVA_0, EXENTO -> 0L;
        };
        return new LineTotals(total - tax, tax, total);
    }

    public static SaleTotals calculate(List<LineImput> inputs) {
        if (inputs.isEmpty()) throw new IllegalArgumentException("La venta no tiene líneas");
        List<LineTotals> lines = new ArrayList<>();
        long sub = 0, tax = 0, total = 0;
        for (LineImput in : inputs) {
            LineTotals l = calculateLine(in);
            lines.add(l);
            sub += l.subtotalCents();
            tax += l.taxCents();
            total += l.totalCents();
        }
        return new SaleTotals(lines, sub, tax, total);
    }

    // División entera con redondeo half-up, solo para números no negativos
    private static long divideRoundHalfUp(long numerator, long denominator) {
        return (numerator + denominator / 2) / denominator;
    }
}