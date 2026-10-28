package com.example.pos.sale;

import java.util.List;

public record SaleTotals(
        List<LineTotals> lines,
        long subtotalCents, long taxCents, long totalCents) {}