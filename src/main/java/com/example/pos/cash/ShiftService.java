package com.example.pos.cash;

import com.example.pos.common.ConflictException;
import com.example.pos.common.NotFoundException;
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

    public ShiftService(CashShiftRepository repo, SaleRepository saleRepo) {
        this.repo = repo;
        this.saleRepo = saleRepo;
    }

    @Transactional
    public ShiftResponse open(OpenShiftRequest r) {
        if (repo.findByStatus(ShiftStatus.OPEN).isPresent()) {
            throw new ConflictException("Ya hay un turno abierto");
        }
        return summary(repo.save(new CashShift(r.openingCents())));
    }

    @Transactional
    public ShiftResponse close(CloseShiftRequest r) {
        CashShift s = repo.findByStatus(ShiftStatus.OPEN)
                .orElseThrow(() -> new ConflictException("No hay un turno abierto"));
        long sales = saleRepo.sumTotal(s.getId(), SaleStatus.COMPLETED);
        s.close(s.getOpeningCents() + sales, r.countedCents());
        return summary(s);
    }

    @Transactional(readOnly = true)
    public ShiftResponse current() {
        return summary(repo.findByStatus(ShiftStatus.OPEN)
                .orElseThrow(() -> new NotFoundException("No hay un turno abierto")));
    }

    @Transactional(readOnly = true)
    public ShiftResponse get(UUID id) {
        return summary(repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Turno no encontrado: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public UUID requireOpenShiftId() {
        return repo.findByStatus(ShiftStatus.OPEN)
                .orElseThrow(() -> new ConflictException("No hay un turno abierto. Abre uno para vender"))
                .getId();
    }

    private ShiftResponse summary(CashShift s) {
        long salesTotal = saleRepo.sumTotal(s.getId(), SaleStatus.COMPLETED);
        long cancelledTotal = saleRepo.sumTotal(s.getId(), SaleStatus.CANCELLED);
        long expected = s.getStatus() == ShiftStatus.OPEN
                ? s.getOpeningCents() + salesTotal     // en vivo mientras está abierto
                : s.getExpectedCents();                // congelado al cerrar
        return new ShiftResponse(
                s.getId(), s.getStatus(), s.getOpeningCents(), s.getOpenedAt(), s.getClosedAt(),
                saleRepo.countByShiftIdAndStatus(s.getId(), SaleStatus.COMPLETED), salesTotal,
                saleRepo.countByShiftIdAndStatus(s.getId(), SaleStatus.CANCELLED), cancelledTotal,
                expected, s.getCountedCents(), s.getDifferenceCents());
    }
}