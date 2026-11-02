package com.example.pos.inventory;

import java.util.UUID;

public record StockResponse(UUID productId, long stock) {}