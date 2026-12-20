package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface YeuCauHoTroRepository extends JpaRepository<YeuCauHoTro, Integer> {
    List<YeuCauHoTro> findAllByOrderByIdDesc();
    Optional<YeuCauHoTro> findTopByPhien_IdAndTrangThaiNot(Integer phien, Loai.TrangThaiHoTro tt);
    long countByTrangThai(Loai.TrangThaiHoTro tt);
}
