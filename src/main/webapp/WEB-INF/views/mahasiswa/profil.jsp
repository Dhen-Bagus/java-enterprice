<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Profil"/>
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
            <div class="page-head">
                <div>
                    <h1>Profil Saya</h1>
                    <p>Kelola informasi akun dan data akademik Anda.</p>
                </div>
                <div class="actions">
                    <a class="btn btn-outline" href="${pageContext.request.contextPath}/akun/password">Ganti Password</a>
                </div>
            </div>

            <div class="grid-2" style="grid-template-columns:minmax(0,0.75fr) minmax(0,1.25fr)">
                <section class="panel">
                    <div class="card-body text-center">
                        <span class="avatar avatar-lg" style="margin-inline:auto">${f:initials(anggota.namaAnggota)}</span>
                        <h3 class="mt-2 mb-0">${anggota.namaAnggota}</h3>
                        <p class="muted small">${anggota.nim}</p>
                        <span class="badge ${anggota.internal ? 'badge-info' : 'badge-neutral'}">${anggota.internal ? 'Mahasiswa Internal' : 'Mahasiswa Eksternal'}</span>
                        <hr class="divider">
                        <ul class="meta-list" style="text-align:left;margin:0">
                            <li><span>Universitas</span><strong>${anggota.universitas}</strong></li>
                            <li><span>Program Studi</span><strong>${empty anggota.programStudi ? '-' : anggota.programStudi}</strong></li>
                            <li><span>Fakultas</span><strong>${empty anggota.fakultas ? '-' : anggota.fakultas}</strong></li>
                            <li><span>Terdaftar</span><strong>${f:date(anggota.tanggalDaftar, 'dd MMMM yyyy')}</strong></li>
                            <li><span>Status</span><strong>${f:status(anggota.statusAnggota)}</strong></li>
                        </ul>
                    </div>
                </section>

                <section class="panel">
                    <div class="card-header"><h3>Edit Data Profil</h3></div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/mahasiswa/profil">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <div class="form-grid">
                                <div class="field span-2">
                                    <label>Nama Lengkap</label>
                                    <input class="input" name="nama" type="text" value="${anggota.namaAnggota}" required maxlength="100">
                                </div>
                                <div class="field">
                                    <label>NIM</label>
                                    <input class="input" type="text" value="${anggota.nim}" disabled>
                                    <div class="field-hint">NIM tidak dapat diubah sendiri. Hubungi petugas bila perlu.</div>
                                </div>
                                <div class="field">
                                    <label>Universitas</label>
                                    <input class="input" type="text" value="${anggota.universitas}" disabled>
                                </div>
                                <div class="field">
                                    <label>Email</label>
                                    <input class="input" name="email" type="email" value="${anggota.email}" maxlength="120">
                                </div>
                                <div class="field">
                                    <label>Nomor Telepon</label>
                                    <input class="input" name="telepon" type="text" value="${anggota.noTelepon}" maxlength="20">
                                </div>
                                <div class="field">
                                    <label>Program Studi</label>
                                    <input class="input" name="program_studi" type="text" value="${anggota.programStudi}" maxlength="100">
                                </div>
                                <div class="field">
                                    <label>Fakultas</label>
                                    <input class="input" name="fakultas" type="text" value="${anggota.fakultas}" maxlength="100">
                                </div>
                            </div>
                            <button class="btn btn-primary" type="submit">Simpan Profil</button>
                        </form>
                    </div>
                </section>
            </div>

            <div class="info-box mt-3">
                <strong>${currentUser.internal ? 'Hak peminjaman aktif' : 'Tanpa hak peminjaman'}</strong>
                <c:choose>
                    <c:when test="${currentUser.internal}">
                        Anda dapat meminjam hingga 3 buku selama 7 hari. Pastikan mengembalikan tepat waktu untuk menghindari denda.
                    </c:when>
                    <c:otherwise>
                        Sebagai mahasiswa universitas lain, Anda dapat membaca koleksi di ruang perpustakaan. Peminjaman untuk dibawa pulang tidak tersedia.
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
