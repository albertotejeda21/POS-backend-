package com.example.pos.cash;

import com.example.pos.common.Actor;
import com.example.pos.common.ConflictException;
import com.example.pos.common.NotFoundException;
import com.example.pos.register.RegisterService;
import com.example.pos.sale.SaleRepository;
import com.example.pos.sale.SaleStatus;
import com.example.pos.sale.ShiftProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class ShiftService implements ShiftProvider {

    private final CashShiftRepository repo;
    private final SaleRepository saleRepo;
    private final RegisterService registerService;

    public ShiftService(CashShiftRepository repo, SaleRepository saleRepo,
                        RegisterService registerService) {
        this.repo = repo;
        this.saleRepo = saleRepo;
        this.registerService = registerService;
    }

    @Transactional
    public ShiftResponse open(OpenShiftRequest r) {
        registerService.lock(r.registerId());   // valida que la caja exista
        if (repo.findByRegisterIdAndStatus(r.registerId(), ShiftStatus.OPEN).isPresent()) {
            throw new ConflictException("Ya hay un turno abierto en esta caja");
        }
        return summary(repo.save(new CashShift(r.registerId(), r.openingCents(), Actor.current())));
    }

    @Transactional
    public ShiftResponse close(CloseShiftRequest r) {
        registerService.lock(r.registerId());   // espera a que terminen las ventas en curso
        CashShift s = repo.findByRegisterIdAndStatus(r.registerId(), ShiftStatus.OPEN)
                .orElseThrow(() -> new ConflictException("No hay un turno abierto en esta caja"));
        long sales = saleRepo.sumTotal(s.getId(), SaleStatus.COMPLETED);
        s.close(s.getOpeningCents() + sales, r.countedCents(), Actor.current());
        return summary(s);
    }

    @Transactional(readOnly = true)
    public ShiftResponse current(UUID registerId) {
        return summary(repo.findByRegisterIdAndStatus(registerId, ShiftStatus.OPEN)
                .orElseThrow(() -> new NotFoundException("No hay un turno abierto en esta caja")));
    }

    @Transactional(readOnly = true)
    public ShiftResponse get(UUID id) {
        return summary(repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Turno no encontrado: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public UUID requireOpenShiftId(UUID registerId) {
        return repo.findByRegisterIdAndStatus(registerId, ShiftStatus.OPEN)
                .orElseThrow(() -> new ConflictException(
                        "No hay un turno abierto en esta caja. Abre uno para vender"))
                .getId();
    }

    private ShiftResponse summary(CashShift s) {
        long salesTotal = saleRepo.sumTotal(s.getId(), SaleStatus.COMPLETED);
        long cancelledTotal = saleRepo.sumTotal(s.getId(), SaleStatus.CANCELLED);
        long expected = s.getStatus() == ShiftStatus.OPEN
                ? s.getOpeningCents() + salesTotal
                : s.getExpectedCents();
        return new ShiftResponse(
                s.getId(), s.getRegisterId(), s.getStatus(), s.getOpeningCents(),
                s.getOpenedBy(), s.getOpenedAt(), s.getClosedBy(), s.getClosedAt(),
                saleRepo.countByShiftIdAndStatus(s.getId(), SaleStatus.COMPLETED), salesTotal,
                saleRepo.countByShiftIdAndStatus(s.getId(), SaleStatus.CANCELLED), cancelledTotal,
                expected, s.getCountedCents(), s.getDifferenceCents());
    }
}