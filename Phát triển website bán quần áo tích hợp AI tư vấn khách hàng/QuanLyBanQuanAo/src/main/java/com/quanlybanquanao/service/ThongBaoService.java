package com.quanlybanquanao.service;

import com.quanlybanquanao.dto.*;
import com.quanlybanquanao.entity.*;
import com.quanlybanquanao.entity.Loai.*;
import com.quanlybanquanao.exception.*;
import com.quanlybanquanao.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor @Transactional
public class ThongBaoService {
    private final ThongBaoRepository repo;

    public void gui(NguoiDung nd, String tieuDe, String noiDung, String duongDan) {
        if (nd == null) return;
        ThongBao t = new ThongBao();
        t.setNguoiDung(nd); t.setTieuDe(tieuDe); t.setNoiDung(noiDung); t.setDuongDan(duongDan);
        repo.save(t);
    }
}
