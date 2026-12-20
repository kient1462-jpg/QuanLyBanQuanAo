package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface BienTheSanPhamRepository extends JpaRepository<BienTheSanPham, Integer> {
    @Query("select b from BienTheSanPham b where b.sanPham.id=:id order by b.mauSac.id, b.kichThuoc.thuTu")
    List<BienTheSanPham> theoSanPham(@Param("id") Integer sanPhamId);

    boolean existsBySanPham_IdAndKichThuoc_IdAndMauSac_Id(Integer sp, Integer kt, Integer mau);

    @Modifying(flushAutomatically = true)
    @Query("update BienTheSanPham b set b.soLuongTon = b.soLuongTon + :sl where b.id=:id and b.soLuongTon + :sl >= 0")
    int thayDoiTon(@Param("id") Integer id, @Param("sl") int soLuong);

    @Query("select b.soLuongTon from BienTheSanPham b where b.id=:id")
    int layTon(@Param("id") Integer id);

    @Query("select b from BienTheSanPham b where b.hoatDong=true and b.soLuongTon <= :nguong order by b.soLuongTon")
    List<BienTheSanPham> sapHet(@Param("nguong") int nguong);

    @Query("select b from BienTheSanPham b where lower(b.sanPham.tenSanPham) like lower(concat('%',:tk,'%')) or lower(b.maSKU) like lower(concat('%',:tk,'%'))")
    Page<BienTheSanPham> timKiem(@Param("tk") String tuKhoa, Pageable p);
}
