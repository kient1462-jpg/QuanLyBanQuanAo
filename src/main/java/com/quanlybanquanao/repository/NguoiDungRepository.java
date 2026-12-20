package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, Integer> {
    Optional<NguoiDung> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<NguoiDung> findByMaDatLai(String maDatLai);
    List<NguoiDung> findByVaiTro_MaVaiTroInOrderByIdDesc(Collection<String> ma);
    long countByVaiTro_MaVaiTro(String ma);
}
