document.addEventListener("submit", function (e) {
  const form = e.target;
  if (form.dataset.xacnhan && !confirm(form.dataset.xacnhan)) {
    e.preventDefault();
    return;
  }
  if (form.dataset.chonglap) {
    if (form.dataset.dangGui) { e.preventDefault(); return; }
    form.dataset.dangGui = "1";
  }
});

const chonDiaChi = document.getElementById("chonDiaChi");
if (chonDiaChi) {
  chonDiaChi.addEventListener("change", function () {
    const o = this.selectedOptions[0];
    if (!o.value && !o.dataset.nguoi) return;
    document.getElementById("nguoiNhan").value = o.dataset.nguoi;
    document.getElementById("soDienThoai").value = o.dataset.sdt;
    document.getElementById("diaChiGiao").value = o.dataset.diachi;
  });
}

const chonPhuongThuc = document.getElementById("phuongThuc");
const khungQR = document.getElementById("khungQR");
if (chonPhuongThuc && khungQR) {
  const capNhatQR = () => { khungQR.hidden = chonPhuongThuc.value !== "CHUYEN_KHOAN"; };
  chonPhuongThuc.addEventListener("change", capNhatQR);
  capNhatQR();
}
