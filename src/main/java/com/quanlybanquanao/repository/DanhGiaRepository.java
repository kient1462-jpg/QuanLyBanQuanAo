package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface DanhGiaRepository extends JpaRepository<DanhGia, Integer> {
    List<DanhGia> findBySanPham_IdAndHienThiTrueOrderByIdDesc(Integer id);
    Optional<DanhGia> findBySanPham_IdAndNguoiDung_Id(Integer sp, Integer nd);
    List<DanhGia> findAllByOrderByIdDesc();
}
