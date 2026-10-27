package com.example.pos.sale;

import com.example.pos.product.TaxType;

public record LineImput(long unitPriceCents, int quantity, TaxType taxType) {};