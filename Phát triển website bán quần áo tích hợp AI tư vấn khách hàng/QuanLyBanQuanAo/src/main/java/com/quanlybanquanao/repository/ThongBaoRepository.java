package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Integer> {
    List<ThongBao> findTop50ByNguoiDung_IdOrderByIdDesc(Integer id);
    long countByNguoiDung_IdAndDaDocFalse(Integer id);
    @Modifying
    @Query("update ThongBao t set t.daDoc=true where t.nguoiDung.id=:id")
    void docTatCa(@Param("id") Integer id);
}
