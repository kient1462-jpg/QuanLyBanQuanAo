package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface ChiTietDonHangRepository extends JpaRepository<ChiTietDonHang, Integer> {
    @Query("select count(c) from ChiTietDonHang c where c.donHang.nguoiDung.id=:nd and c.bienThe.sanPham.id=:sp and c.donHang.trangThai=:tt")
    long demTheoTrangThai(@Param("nd") Integer nguoiDung, @Param("sp") Integer sanPham, @Param("tt") Loai.TrangThaiDon trangThai);

    default long demDaMua(Integer nguoiDung, Integer sanPham) {
        return demTheoTrangThai(nguoiDung, sanPham, Loai.TrangThaiDon.DA_GIAO);
    }
}
