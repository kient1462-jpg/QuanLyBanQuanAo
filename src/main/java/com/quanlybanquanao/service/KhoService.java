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
public class KhoService {
    private final BienTheSanPhamRepository repo;
    private final LichSuKhoRepository lichSuRepo;

    public void thayDoi(BienTheSanPham bt, int soLuong, String loai, String ghiChu, NguoiDung nguoi) {
        if (soLuong == 0) throw new NghiepVuException("Số lượng thay đổi phải khác 0");
        if (repo.thayDoiTon(bt.getId(), soLuong) == 0)
            throw new NghiepVuException("Không đủ tồn kho cho " + bt.getSanPham().getTenSanPham()
                    + " (" + bt.getMauSac().getTenMau() + ", size " + bt.getKichThuoc().getTenKichThuoc() + ")");
        LichSuKho ls = new LichSuKho();
        ls.setBienThe(bt); ls.setLoaiGiaoDich(loai); ls.setSoLuongThayDoi(soLuong);
        ls.setTonSauThayDoi(repo.layTon(bt.getId()));
        ls.setGhiChu(ghiChu); ls.setNguoiThucHien(nguoi);
        lichSuRepo.save(ls);
    }
}
