package com.quanlybanquanao.repository;

import com.quanlybanquanao.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

public interface TinNhanChatRepository extends JpaRepository<TinNhanChat, Integer> {
    List<TinNhanChat> findByPhien_IdOrderById(Integer id);
    List<TinNhanChat> findTop10ByPhien_IdOrderByIdDesc(Integer id);
}
