package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface ChiTietGioHangRepository extends JpaRepository<ChiTietGioHang, Integer> {
    List<ChiTietGioHang> findByGioHang_NguoiDung_IdOrderById(Integer nguoiDungId);
    Optional<ChiTietGioHang> findByGioHang_IdAndBienThe_Id(Integer gioHang, Integer bienThe);
    Optional<ChiTietGioHang> findByIdAndGioHang_NguoiDung_Id(Integer id, Integer nguoiDungId);
}
