package com.quanlybanquanao;

import com.quanlybanquanao.util.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LogicTest {
    @Test void docSoDoTiengViet() {
        assertEquals(168, VanBanUtil.docChieuCao("mình cao 1m68 nặng 55kg"));
        assertEquals(55, VanBanUtil.docCanNang("mình cao 1m68 nặng 55kg"));
        assertEquals(1_500_000L, VanBanUtil.docNganSach("tầm 1tr5"));
        assertEquals(500_000L, VanBanUtil.docNganSach("dưới 500k"));
    }

    @Test void trichSoTienDeChanGiaBia() {
        assertEquals(List.of(189_000L, 99_000L), VanBanUtil.trichSoTien("Giá 189.000đ, giảm còn 99k"));
        assertTrue(VanBanUtil.trichSoTien("cao 1m68, giao 1-2 ngày").isEmpty());
    }

    @Test void chonSize() {
        var bang = List.of(new TinhSize.DongSize("S", 150, 165, 40, 52, null, null, null),
                new TinhSize.DongSize("M", 160, 170, 53, 60, null, null, null),
                new TinhSize.DongSize("L", 165, 175, 61, 68, null, null, null));
        var soDo = new TinhSize.SoDo(168, 57, null, null, null);
        assertEquals(1, TinhSize.chon(bang, soDo, "VUA", "VUA").viTri());
        assertEquals(2, TinhSize.chon(bang, soDo, "RONG", "VUA").viTri());
        assertTrue(TinhSize.chon(bang, new TinhSize.SoDo(200, 120, null, null, null), "VUA", "VUA").ngoaiBang());
    }
}
