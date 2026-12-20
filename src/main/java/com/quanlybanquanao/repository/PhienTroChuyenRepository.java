package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface PhienTroChuyenRepository extends JpaRepository<PhienTroChuyen, Integer> {
    Optional<PhienTroChuyen> findByMaPhien(String maPhien);
    Optional<PhienTroChuyen> findTopByNguoiDung_IdAndTrangThaiNotOrderByIdDesc(Integer id, Loai.TrangThaiPhien tt);
}
