(function () {
  const $ = id => document.getElementById(id);
  const khung = $("khungChat");
  if (!khung) return;
  const vungTin = $("chatTin");
  const token = document.querySelector('meta[name="_csrf"]').content;
  const tenHeader = document.querySelector('meta[name="_csrf_header"]').content;
  let maPhien = null, tinCuoi = 0, trangThai = "AI", dangGui = false, henGio = null;

  const luu = v => { try { sessionStorage.setItem("chatMo", v); } catch (e) {} };
  const daMo = () => { try { return sessionStorage.getItem("chatMo") === "1"; } catch (e) { return false; } };

  async function goi(url, tuyChon = {}) {
    const headers = Object.assign({}, tuyChon.headers);
    if (tuyChon.method === "POST") headers[tenHeader] = token;
    const res = await fetch(url, Object.assign({}, tuyChon, { headers }));
    const loaiNoiDung = res.headers.get("content-type") || "";
    if (!loaiNoiDung.includes("application/json")) throw new Error("Phiên làm việc đã hết hạn, vui lòng tải lại trang.");
    const duLieu = await res.json();
    if (!res.ok) throw new Error(duLieu.loi || "Không gửi được, vui lòng thử lại.");
    return duLieu;
  }

  function taoPhanTu(the, lop, chu) {
    const x = document.createElement(the);
    if (lop) x.className = lop;
    if (chu !== undefined) x.textContent = chu;
    return x;
  }

  function veTin(t) {
    const nhan = t.nguoiGui === "NHANVIEN" ? "👩‍💼 Nhân viên: " : "";
    const bong = taoPhanTu("div", "bong " + t.nguoiGui, nhan + t.noiDung);
    bong.title = t.gio;
    vungTin.appendChild(bong);
    t.sanPham.forEach(sp => {
      const a = taoPhanTu("a", "chat-sp");
      a.href = sp.duongDan;
      const img = taoPhanTu("img");
      img.src = sp.anh; img.alt = sp.ten;
      const chu = taoPhanTu("div");
      chu.append(taoPhanTu("div", "", sp.ten), taoPhanTu("span", "gia", Number(sp.gia).toLocaleString("vi-VN") + "đ"));
      if (Number(sp.gia) < Number(sp.giaGoc)) chu.append(taoPhanTu("del", "", Number(sp.giaGoc).toLocaleString("vi-VN") + "đ"));
      a.append(img, chu);
      vungTin.appendChild(a);
    });
  }

  function hienThi(d) {
    if (d.maPhien !== maPhien) {
      maPhien = d.maPhien; tinCuoi = 0; vungTin.replaceChildren();
      veTin({ nguoiGui: "AI", noiDung: "Xin chào! Mình giúp bạn chọn size, phối đồ, tìm sản phẩm, tra cứu đơn và giải đáp chính sách.", gio: "", sanPham: [] });
    }
    let coMoi = false;
    d.tinNhan.filter(t => t.id > tinCuoi).forEach(t => { veTin(t); tinCuoi = t.id; coMoi = true; });
    trangThai = d.trangThai;
    $("chatTrangThai").textContent = trangThai === "CHO_NHAN_VIEN" ? "Đang chờ nhân viên…"
      : trangThai === "NHAN_VIEN_HO_TRO" ? "Nhân viên đang hỗ trợ" : "Trợ lý AI";
    if (coMoi) vungTin.scrollTop = vungTin.scrollHeight;
  }

  function baoLoi(thongBao) {
    vungTin.appendChild(taoPhanTu("div", "bong HETHONG", "⚠️ " + thongBao));
    vungTin.scrollTop = vungTin.scrollHeight;
  }

  async function thucHien(url, tuyChon, tamHien) {
    if (dangGui) return false;
    dangGui = true;
    let bongTam = null;
    if (tamHien) { bongTam = taoPhanTu("div", "bong KHACH", tamHien); vungTin.appendChild(bongTam); vungTin.scrollTop = vungTin.scrollHeight; }
    $("chatDangGo").textContent = trangThai === "AI" ? "Đang trả lời…" : "Đang gửi…";
    $("chatDangGo").hidden = false;
    try {
      const d = await goi(url, tuyChon);
      if (bongTam) bongTam.remove();
      hienThi(d);
      return true;
    } catch (e) {
      if (bongTam) bongTam.remove();
      baoLoi(e.message);
      return false;
    } finally {
      dangGui = false;
      $("chatDangGo").hidden = true;
    }
  }

  const sanPhamHienTai = () => $("spHienTai") ? Number($("spHienTai").value) : null;
  const guiJson = duLieu => ({ method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(duLieu) });

  async function guiCau(cau) {
    return thucHien("/api/chatbot/gui", guiJson({ noiDung: cau, sanPhamId: sanPhamHienTai() }), cau);
  }

  async function mo() {
    khung.hidden = false; luu("1");
    await thucHien("/api/chatbot/lichsu", {});
    clearInterval(henGio);

    henGio = setInterval(async () => {
      if (trangThai !== "AI" && !dangGui) {
        try { hienThi(await goi("/api/chatbot/lichsu")); } catch (e) { clearInterval(henGio); }
      }
    }, 5000);
  }
  function dong() { khung.hidden = true; luu("0"); clearInterval(henGio); }

  $("nutChat").addEventListener("click", () => khung.hidden ? mo() : dong());
  $("chatDong").addEventListener("click", dong);
  $("chatMoi").addEventListener("click", () => {
    if (confirm("Bắt đầu cuộc trò chuyện mới?")) thucHien("/api/chatbot/moi", { method: "POST" });
  });
  $("chatGapNv").addEventListener("click", () => thucHien("/api/chatbot/chuyennhanvien", { method: "POST" }));
  document.querySelectorAll("[data-cau]").forEach(n => n.addEventListener("click", () => guiCau(n.dataset.cau)));
  $("nutSize").addEventListener("click", () => { $("formSize").hidden = !$("formSize").hidden; $("formAnh").hidden = true; });
  $("nutAnh").addEventListener("click", () => { $("formAnh").hidden = !$("formAnh").hidden; $("formSize").hidden = true; });

  $("formChat").addEventListener("submit", async e => {
    e.preventDefault();
    const o = $("chatNhap"), cau = o.value.trim();
    if (!cau || dangGui) return;
    o.value = "";
    if (!(await guiCau(cau))) o.value = cau;
  });

  $("formSize").addEventListener("submit", async e => {
    e.preventDefault();
    const d = {};
    new FormData(e.target).forEach((v, k) => d[k] = v === "" ? null : (k === "kieuMac" || k === "loai" ? v : Number(v)));
    d.sanPhamId = sanPhamHienTai();
    if (await thucHien("/api/chatbot/tuvansize", guiJson(d))) e.target.hidden = true;
  });

  $("formAnh").addEventListener("submit", async e => {
    e.preventDefault();
    const tep = e.target.anh.files[0];
    if (!tep) return;
    if (!["image/jpeg", "image/png"].includes(tep.type)) return baoLoi("Chỉ chấp nhận ảnh JPG hoặc PNG.");
    if (tep.size > 5 * 1024 * 1024) return baoLoi("Ảnh tối đa 5MB.");
    if (await thucHien("/api/chatbot/timanh", { method: "POST", body: new FormData(e.target) })) { e.target.reset(); e.target.hidden = true; }
  });

  if (daMo()) mo();
})();
