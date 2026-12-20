package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface LichSuKhoRepository extends JpaRepository<LichSuKho, Integer> {
    List<LichSuKho> findTop50ByOrderByIdDesc();
}
