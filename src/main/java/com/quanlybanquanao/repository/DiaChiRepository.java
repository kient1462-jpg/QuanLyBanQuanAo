package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface DiaChiRepository extends JpaRepository<DiaChi, Integer> {
    List<DiaChi> findByNguoiDung_IdOrderByMacDinhDescIdDesc(Integer id);
    Optional<DiaChi> findByIdAndNguoiDung_Id(Integer id, Integer nguoiDungId);
}
