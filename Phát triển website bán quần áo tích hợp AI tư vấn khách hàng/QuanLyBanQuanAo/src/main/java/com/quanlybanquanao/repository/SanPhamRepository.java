package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface SanPhamRepository extends JpaRepository<SanPham, Integer>, JpaSpecificationExecutor<SanPham> {

    @Query("select s from SanPham s where s.hoatDong=true and s.danhMuc.hoatDong=true and s.thuongHieu.hoatDong=true")
    List<SanPham> dangBan();

    @Modifying(flushAutomatically = true)
    @Query("update SanPham s set s.daBan = case when s.daBan + :sl < 0 then 0 else s.daBan + :sl end where s.id=:id")
    void congDaBan(@Param("id") Integer id, @Param("sl") int soLuong);
}
