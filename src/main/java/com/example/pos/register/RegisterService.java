package com.example.pos.register;

import com.example.pos.common.ConflictException;
import com.example.pos.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class RegisterService {

    private final RegisterRepository repo;

    public RegisterService(RegisterRepository repo) { this.repo = repo; }

    @Transactional
    public RegisterResponse create(RegisterRequest r) {
        String code = r.code().trim().toUpperCase();
        if (repo.existsByCode(code)) {
            throw new ConflictException("Ya existe la caja " + code);
        }
        return RegisterResponse.from(repo.save(new Register(code, r.name().trim())));
    }

    @Transactional(readOnly = true)
    public List<RegisterResponse> list() {
        return repo.findAll().stream().map(RegisterResponse::from).toList();
    }

    /** Bloquea la caja hasta el fin de la transacción que llama. */
    @Transactional
    public void lock(UUID registerId) {
        find(registerId);
    }

    /** Bloquea la caja y entrega su siguiente folio. Se deshace si la transacción falla. */
    @Transactional
    public long nextFolio(UUID registerId) {
        Register r = find(registerId);
        if (!r.isActive()) {
            throw new ConflictException("La caja " + r.getCode() + " está desactivada");
        }
        return r.nextFolio();
    }

    private Register find(UUID id) {
        return repo.findForUpdate(id)
                .orElseThrow(() -> new NotFoundException("Caja no encontrada: " + id));
    }
}