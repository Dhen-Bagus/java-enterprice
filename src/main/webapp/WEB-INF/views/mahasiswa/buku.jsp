<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="${buku.judulBuku}"/>
<!DOCTYPE html>
<html lang="id">
<head>
    <%@ include file="/WEB-INF/views/components/head.jsp" %>
</head>
<body>
<div class="public-shell">
    <%@ include file="/WEB-INF/views/components/student-nav.jsp" %>
    <main class="public-main">
        <div class="container" style="padding-top:2rem;padding-bottom:3rem">
            <%@ include file="/WEB-INF/views/components/flash.jsp" %>
            <div class="detail-grid">
                <div class="detail-cover cover-${buku.idBuku % 5}">
                    <span class="initials">${buku.inisial}</span>
                </div>
                <div>
                    <span class="eyebrow">${buku.kategoriNama}</span>
                    <h1 style="font-size:2.2rem">${buku.judulBuku}</h1>
                    <p class="muted">${empty buku.penulis ? 'Penulis tidak tercatat' : buku.penulis}</p>

                    <ul class="meta-list mt-2">
                        <li><span>Kode Buku</span><strong>${buku.kodeBuku}</strong></li>
                        <li><span>Penerbit</span><strong>${empty buku.penerbit ? '-' : buku.penerbit}</strong></li>
                        <li><span>Tahun</span><strong>${empty buku.tahunTerbit ? '-' : buku.tahunTerbit}</strong></li>
                        <li><span>ISBN</span><strong>${empty buku.isbn ? '-' : buku.isbn}</strong></li>
                        <li><span>Lokasi Rak</span><strong>${empty buku.lokasiRak ? '-' : buku.lokasiRak}</strong></li>
                        <li><span>Ketersediaan</span><strong>${buku.stokTersedia} dari ${buku.stokTotal} eksemplar</strong></li>
                    </ul>

                    <c:choose>
                        <c:when test="${not currentUser.internal}">
                            <div class="info-box">
                                <strong>Layanan baca di tempat</strong>
                                Mahasiswa universitas lain dapat membaca buku ini di ruang perpustakaan. Peminjaman untuk dibawa pulang hanya tersedia bagi mahasiswa Universitas Budi Luhur.
                            </div>
                        </c:when>
                        <c:when test="${buku.stokTersedia <= 0}">
                            <div class="alert alert-warning"><span>Stok buku ini sedang habis. Silakan periksa kembali nanti.</span></div>
                        </c:when>
                        <c:otherwise>
                            <section class="panel">
                                <div class="card-header"><h3>Ajukan Peminjaman</h3></div>
                                <div class="card-body">
                                    <form method="post" action="${pageContext.request.contextPath}/mahasiswa/pinjam">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id_buku" value="${buku.idBuku}">
                                        <div class="form-grid">
                                            <div class="field">
                                                <label for="jumlah">Jumlah Buku</label>
                                                <input class="input" id="jumlah" name="jumlah" type="number" min="1"
                                                       max="${buku.stokTersedia < maksPinjam ? buku.stokTersedia : maksPinjam}" value="1" required>
                                                <div class="field-hint">Maksimal ${maksPinjam} buku per pengajuan.</div>
                                            </div>
                                            <div class="field">
                                                <label>Masa Pinjam</label>
                                                <input class="input" type="text" value="${lamaPinjam} hari" disabled>
                                            </div>
                                            <div class="field span-2">
                                                <label for="catatan">Catatan (opsional)</label>
                                                <textarea class="textarea" id="catatan" name="catatan" maxlength="300" placeholder="Kebutuhan khusus atau keterangan tambahan"></textarea>
                                            </div>
                                        </div>
                                        <button class="btn btn-primary" type="submit">Kirim Pengajuan</button>
                                        <a class="btn btn-ghost" href="${pageContext.request.contextPath}/mahasiswa/katalog">Kembali ke katalog</a>
                                    </form>
                                </div>
                            </section>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </main>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
