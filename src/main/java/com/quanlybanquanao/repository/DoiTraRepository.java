package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface DoiTraRepository extends JpaRepository<DoiTra, Integer> {
    List<DoiTra> findByNguoiDung_IdOrderByIdDesc(Integer id);
    List<DoiTra> findAllByOrderByIdDesc();
    boolean existsByDonHang_IdAndTrangThaiIn(Integer don, Collection<Loai.TrangThaiDoiTra> tt);
}
