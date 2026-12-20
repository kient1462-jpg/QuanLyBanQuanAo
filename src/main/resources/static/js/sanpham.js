(function () {
  let mauChon = null, sizeChon = null;
  const nutMau = document.querySelectorAll("#chonMau button");
  const nutSize = document.querySelectorAll("#chonSize button");
  const ton = document.getElementById("tonKho");
  const timBienThe = () => window.BIEN_THE.find(b => b.mauId === mauChon && b.size === sizeChon);

  function capNhat() {
    nutMau.forEach(n => n.classList.toggle("chon", Number(n.dataset.id) === mauChon));
    nutSize.forEach(n => {
      const co = window.BIEN_THE.some(b => b.size === n.dataset.size && b.ton > 0 && (mauChon === null || b.mauId === mauChon));
      n.disabled = !co;
      if (!co && sizeChon === n.dataset.size) sizeChon = null;
      n.classList.toggle("chon", n.dataset.size === sizeChon);
    });
    const b = timBienThe();
    ton.textContent = b ? "Còn " + b.ton + " sản phẩm" : "Chọn màu và kích thước";
    if (b) document.getElementById("soLuong").max = Math.min(20, b.ton);
  }
  nutMau.forEach(n => n.addEventListener("click", () => { mauChon = Number(n.dataset.id); capNhat(); }));
  nutSize.forEach(n => n.addEventListener("click", () => { sizeChon = n.dataset.size; capNhat(); }));

  document.querySelectorAll(".formMua").forEach(f => f.addEventListener("submit", e => {
    const b = timBienThe();
    const sl = Number(document.getElementById("soLuong").value);
    if (!b || !Number.isInteger(sl) || sl < 1 || sl > Math.min(20, b.ton)) {
      e.preventDefault();
      alert(!b ? "Vui lòng chọn màu và kích thước." : "Số lượng không hợp lệ.");
      return;
    }
    f.querySelector("[name=bienTheId]").value = b.id;
    f.querySelector("[name=soLuong]").value = sl;
  }));
  capNhat();
})();
