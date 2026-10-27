package com.example.pos.product;

import com.example.pos.common.ConflictException;
import com.example.pos.common.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) { this.repo = repo; }

    @Transactional
    public ProductResponse create(ProductRequest r) {
        if (repo.existsByBarcode(r.barcode())) {
            throw new ConflictException("Ya existe un producto con el código " + r.barcode());
        }
        Product p = new Product(r.barcode(), r.name(), r.priceCents(), r.taxType());
        return ProductResponse.from(repo.save(p));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(UUID id) {
        return ProductResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public ProductResponse getByBarcode(String barcode) {
        return repo.findByBarcode(barcode)
                .map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("No existe el código " + barcode));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> list(Pageable pageable) {
        return repo.findAll(pageable).map(ProductResponse::from);
    }

    @Transactional
    public ProductResponse update(UUID id, ProductRequest r) {
        Product p = find(id);
        repo.findByBarcode(r.barcode()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new ConflictException("Ese código ya pertenece a otro producto");
            }
        });
        p.update(r.barcode(), r.name(), r.priceCents(), r.taxType());
        return ProductResponse.from(p); // JPA guarda el cambio al cerrar la transacción
    }

    @Transactional
    public void deactivate(UUID id) {
        find(id).deactivate();
    }

    private Product find(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + id));
    }
}