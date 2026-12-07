<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Detail Anggota"/>
<c:set var="active" value="anggota"/>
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
                    <h1>${anggota.namaAnggota}</h1>
                    <p>${anggota.nim} · ${anggota.universitas}</p>
                </div>
                <div class="actions"><a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/anggota">&larr; Kembali</a></div>
            </div>

            <div class="grid-2" style="grid-template-columns:minmax(0,1.15fr) minmax(0,0.85fr)">
                <section class="panel">
                    <div class="card-header"><h3>Data Anggota</h3><span class="badge ${f:badge(anggota.statusAnggota)}">${f:status(anggota.statusAnggota)}</span></div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/admin/anggota/simpan">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${anggota.idAnggota}">
                            <div class="form-grid">
                                <div class="field">
                                    <label>NIM</label>
                                    <input class="input" name="nim" type="text" value="${anggota.nim}" required maxlength="20">
                                </div>
                                <div class="field">
                                    <label>Nama</label>
                                    <input class="input" name="nama" type="text" value="${anggota.namaAnggota}" required maxlength="100">
                                </div>
                                <div class="field">
                                    <label>Jenis</label>
                                    <select class="select" name="jenis">
                                        <option value="INTERNAL" ${anggota.internal ? 'selected' : ''}>Internal</option>
                                        <option value="EKSTERNAL" ${anggota.eksternal ? 'selected' : ''}>Eksternal</option>
                                    </select>
                                </div>
                                <div class="field">
                                    <label>Universitas</label>
                                    <input class="input" name="universitas" type="text" value="${anggota.universitas}" maxlength="150">
                                </div>
                                <div class="field">
                                    <label>Program Studi</label>
                                    <input class="input" name="program_studi" type="text" value="${anggota.programStudi}" maxlength="100">
                                </div>
                                <div class="field">
                                    <label>Fakultas</label>
                                    <input class="input" name="fakultas" type="text" value="${anggota.fakultas}" maxlength="100">
                                </div>
                                <div class="field">
                                    <label>Email</label>
                                    <input class="input" name="email" type="email" value="${anggota.email}" maxlength="120">
                                </div>
                                <div class="field">
                                    <label>Telepon</label>
                                    <input class="input" name="telepon" type="text" value="${anggota.noTelepon}" maxlength="20">
                                </div>
                                <div class="field span-2">
                                    <label>Status Akun</label>
                                    <select class="select" name="status">
                                        <option value="AKTIF" ${anggota.statusAnggota == 'AKTIF' ? 'selected' : ''}>Aktif</option>
                                        <option value="NONAKTIF" ${anggota.statusAnggota == 'NONAKTIF' ? 'selected' : ''}>Nonaktif</option>
                                        <option value="DIBLOKIR" ${anggota.statusAnggota == 'DIBLOKIR' ? 'selected' : ''}>Diblokir</option>
                                    </select>
                                </div>
                            </div>
                            <button class="btn btn-primary" type="submit">Simpan Perubahan</button>
                        </form>
                    </div>
                </section>

                <div>
                    <section class="panel mb-2">
                        <div class="card-header"><h3>Informasi Akun</h3></div>
                        <div class="card-body">
                            <ul class="meta-list">
                                <li><span>ID Anggota</span><strong>#${anggota.idAnggota}</strong></li>
                                <li><span>Terdaftar</span><strong>${f:date(anggota.tanggalDaftar, 'dd MMMM yyyy')}</strong></li>
                                <li><span>Login Terakhir</span><strong>${empty anggota.lastLoginAt ? 'Belum pernah' : f:datetime(anggota.lastLoginAt, 'dd MMM yyyy HH:mm')}</strong></li>
                                <li><span>Hak Pinjam</span><strong>${anggota.internal ? 'Diizinkan' : 'Tidak diizinkan'}</strong></li>
                            </ul>
                            <form method="post" action="${pageContext.request.contextPath}/admin/anggota/status" class="flex gap-1">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${anggota.idAnggota}">
                                <input type="hidden" name="status" value="${anggota.statusAnggota == 'AKTIF' ? 'NONAKTIF' : 'AKTIF'}">
                                <button class="btn ${anggota.statusAnggota == 'AKTIF' ? 'btn-danger' : 'btn-accent'} btn-sm" type="submit">
                                    ${anggota.statusAnggota == 'AKTIF' ? 'Nonaktifkan Akun' : 'Aktifkan Akun'}
                                </button>
                            </form>
                        </div>
                    </section>

                    <section class="panel">
                        <div class="card-header"><h3>Riwayat Peminjaman</h3></div>
                        <div class="table-wrap">
                            <table class="table">
                                <thead><tr><th>Kode</th><th>Tanggal</th><th>Status</th></tr></thead>
                                <tbody>
                                <c:forEach var="p" items="${riwayat}">
                                    <tr>
                                        <td data-label="Kode"><a href="${pageContext.request.contextPath}/admin/peminjaman?id=${p.idPeminjaman}">${p.kodePeminjaman}</a></td>
                                        <td data-label="Tanggal"><span class="small">${f:date(p.tanggalPinjam, 'dd MMM yyyy')}</span></td>
                                        <td data-label="Status"><span class="badge ${f:badge(p.statusPeminjaman)}">${f:status(p.statusPeminjaman)}</span></td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty riwayat}">
                                    <tr><td colspan="3" class="text-center muted" style="padding:1.5rem">Belum ada riwayat.</td></tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </section>
                </div>
            </div>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
