<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="${empty buku ? 'Tambah Buku' : 'Edit Buku'}"/>
<c:set var="active" value="buku"/>
<!DOCTYPE html>
<html lang="id">
<head>
    <%@ include file="/WEB-INF/views/components/head.jsp" %>
</head>
<body>
<div class="app-shell">
    <%@ include file="/WEB-INF/views/components/admin-sidebar.jsp" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/components/admin-topbar.jsp" %>
        <main class="content">
            <%@ include file="/WEB-INF/views/components/flash.jsp" %>

            <div class="page-head">
                <div>
                    <h1>${empty buku ? 'Tambah Buku Baru' : 'Edit Data Buku'}</h1>
                    <p>${empty buku ? 'Daftarkan koleksi baru ke dalam katalog.' : 'Perbarui informasi koleksi yang sudah ada.'}</p>
                </div>
                <div class="actions">
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/buku">&larr; Kembali</a>
                </div>
            </div>

            <form method="post" action="${pageContext.request.contextPath}/admin/buku/simpan">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${not empty buku}"><input type="hidden" name="id" value="${buku.idBuku}"></c:if>

                <div class="grid-2">
                    <section class="panel">
                        <div class="card-header"><h3>Informasi Utama</h3></div>
                        <div class="card-body">
                            <div class="field">
                                <label for="judul_buku">Judul Buku <span style="color:var(--danger)">*</span></label>
                                <input class="input" id="judul_buku" name="judul_buku" type="text" value="${buku.judulBuku}" required maxlength="150">
                            </div>
                            <div class="form-grid">
                                <div class="field">
                                    <label for="kode_buku">Kode Buku <span style="color:var(--danger)">*</span></label>
                                    <input class="input" id="kode_buku" name="kode_buku" type="text" value="${buku.kodeBuku}" required maxlength="30" placeholder="BK011">
                                </div>
                                <div class="field">
                                    <label for="id_kategori">Kategori <span style="color:var(--danger)">*</span></label>
                                    <select class="select" id="id_kategori" name="id_kategori" required>
                                        <option value="">Pilih kategori</option>
                                        <c:forEach var="k" items="${kategoriList}">
                                            <option value="${k.idKategori}" ${buku.idKategori == k.idKategori ? 'selected' : ''}>${k.namaKategori}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="field">
                                    <label for="penulis">Penulis</label>
                                    <input class="input" id="penulis" name="penulis" type="text" value="${buku.penulis}" maxlength="100">
                                </div>
                                <div class="field">
                                    <label for="penerbit">Penerbit</label>
                                    <input class="input" id="penerbit" name="penerbit" type="text" value="${buku.penerbit}" maxlength="100">
                                </div>
                                <div class="field">
                                    <label for="tahun_terbit">Tahun Terbit</label>
                                    <input class="input" id="tahun_terbit" name="tahun_terbit" type="number" min="1000" max="2100" value="${buku.tahunTerbit}" placeholder="2024">
                                </div>
                                <div class="field">
                                    <label for="isbn">ISBN</label>
                                    <input class="input" id="isbn" name="isbn" type="text" value="${buku.isbn}" maxlength="20">
                                </div>
                                <div class="field">
                                    <label for="lokasi_rak">Lokasi Rak</label>
                                    <input class="input" id="lokasi_rak" name="lokasi_rak" type="text" value="${buku.lokasiRak}" maxlength="50" placeholder="A-01">
                                </div>
                                <div class="field">
                                    <label for="stok_total">Stok Total <span style="color:var(--danger)">*</span></label>
                                    <input class="input" id="stok_total" name="stok_total" type="number" min="0" value="${empty buku ? 1 : buku.stokTotal}" required>
                                </div>
                            </div>
                        </div>
                    </section>

                    <div>
                        <section class="panel mb-2">
                            <div class="card-header"><h3>Ringkasan Stok</h3></div>
                            <div class="card-body">
                                <c:choose>
                                    <c:when test="${empty buku}">
                                        <p class="muted">Stok tersedia akan sama dengan stok total saat buku baru ditambahkan.</p>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="stat-strip" style="grid-template-columns:1fr 1fr;margin-bottom:0">
                                            <div class="stat"><span class="k">Sedang Dipinjam</span><span class="v">${buku.stokDipinjam}</span></div>
                                            <div class="stat"><span class="k">Tersedia</span><span class="v">${buku.stokTersedia}</span></div>
                                        </div>
                                        <p class="field-hint mt-2">Stok tersedia dihitung otomatis: stok total dikurangi buku yang sedang dipinjam. Stok total tidak boleh lebih kecil dari ${buku.stokDipinjam}.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </section>

                        <section class="panel">
                            <div class="card-body">
                                <button class="btn btn-primary btn-block" type="submit">${empty buku ? 'Simpan Buku' : 'Simpan Perubahan'}</button>
                                <a class="btn btn-ghost btn-block mt-1" href="${pageContext.request.contextPath}/admin/buku">Batal</a>
                            </div>
                        </section>
                    </div>
                </div>
            </form>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
