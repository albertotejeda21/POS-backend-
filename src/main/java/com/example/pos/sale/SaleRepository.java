package com.example.pos.sale;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface SaleRepository extends JpaRepository<Sale, UUID> {

    //@Query(value = "select nextval('sale_folio_seq')", nativeQuery = true)
    
    //long nextFolio();

    @Query("select coalesce(sum(s.totalCents), 0) from Sale s where s.shiftId = :shiftId and s.status = :status")
long sumTotal(@Param("shiftId") UUID shiftId, @Param("status") SaleStatus status);

long countByShiftIdAndStatus(UUID shiftId, SaleStatus status);

}