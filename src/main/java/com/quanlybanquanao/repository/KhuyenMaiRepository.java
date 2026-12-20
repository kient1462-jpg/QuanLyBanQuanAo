package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface KhuyenMaiRepository extends JpaRepository<KhuyenMai, Integer> {
    Optional<KhuyenMai> findByMaCodeIgnoreCase(String ma);

    @Modifying(flushAutomatically = true)
    @Query("update KhuyenMai k set k.daDung = k.daDung + 1 where k.id=:id and k.daDung < k.soLuong")
    int suDung(@Param("id") Integer id);

    @Modifying(flushAutomatically = true)
    @Query("update KhuyenMai k set k.daDung = k.daDung - 1 where k.id=:id and k.daDung > 0")
    int hoanLai(@Param("id") Integer id);
}
