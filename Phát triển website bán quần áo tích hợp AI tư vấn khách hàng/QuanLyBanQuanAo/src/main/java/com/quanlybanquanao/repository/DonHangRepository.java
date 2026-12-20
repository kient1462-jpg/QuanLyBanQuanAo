package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface DonHangRepository extends JpaRepository<DonHang, Integer> {
    Optional<DonHang> findByMaDonIgnoreCase(String maDon);
    List<DonHang> findByNguoiDung_IdOrderByIdDesc(Integer id);
    Page<DonHang> findByTrangThai(Loai.TrangThaiDon trangThai, Pageable p);
    long countByTrangThai(Loai.TrangThaiDon trangThai);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DonHang d where d.id=:id")
    Optional<DonHang> khoaTheoId(@Param("id") Integer id);

    List<DonHang> findByTrangThaiAndNgayCapNhatAfter(Loai.TrangThaiDon t, LocalDateTime tu);
    List<DonHang> findByTrangThai(Loai.TrangThaiDon t);

    @Query("select d from DonHang d left join fetch d.vanChuyen where d.trangThai = :t")
    List<DonHang> findByTrangThaiKemVanChuyen(@Param("t") Loai.TrangThaiDon t);
}
