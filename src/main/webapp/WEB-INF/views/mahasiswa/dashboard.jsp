<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Dashboard"/>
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

            <section class="hello">
                <h1>Selamat datang, ${currentUser.nama}.</h1>
                <p>${currentUser.universitas} · ${currentUser.internal ? 'Mahasiswa internal — berhak meminjam buku' : 'Mahasiswa eksternal — layanan baca di tempat'}</p>
                <div class="hello-actions">
                    <a class="btn btn-accent btn-sm" href="${pageContext.request.contextPath}/mahasiswa/katalog">Telusuri Katalog</a>
                    <c:if test="${currentUser.internal}">
                        <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/mahasiswa/peminjaman">Peminjaman Saya</a>
                    </c:if>
                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/mahasiswa/pengembalian">Status Pengembalian</a>
                </div>
            </section>

            <div class="stat-strip">
                <div class="stat">
                    <span class="k">Peminjaman Aktif</span>
                    <span class="v">${peminjamanAktif.size()}</span>
                    <span class="h">Sedang berjalan</span>
                </div>
                <div class="stat">
                    <span class="k">Buku Dipinjam</span>
                    <span class="v">${sisaPinjaman}</span>
                    <span class="h">Dari maksimal ${maksPinjam} buku</span>
                </div>
                <div class="stat">
                    <span class="k">Masa Pinjam</span>
                    <span class="v">${lamaPinjam}<span style="font-size:.9rem"> hari</span></span>
                    <span class="h">Per transaksi</span>
                </div>
                <div class="stat">
                    <span class="k">Pengembalian</span>
                    <span class="v">${pengembalianList.size()}</span>
                    <span class="h">Pengajuan terakhir</span>
                </div>
            </div>

            <c:if test="${currentUser.eksternal}">
                <div class="info-box mb-3">
                    <strong>Layanan mahasiswa universitas lain</strong>
                    Anda dapat membaca koleksi di ruang perpustakaan. Peminjaman untuk dibawa pulang hanya tersedia bagi mahasiswa Universitas Budi Luhur.
                </div>
            </c:if>

            <div class="grid-2" style="grid-template-columns:minmax(0,1.4fr) minmax(0,0.6fr)">
                <section class="panel">
                    <div class="card-header">
                        <h3>Peminjaman Aktif</h3>
                        <a class="small" href="${pageContext.request.contextPath}/mahasiswa/peminjaman">Lihat semua</a>
                    </div>
                    <div class="card-body">
                        <c:choose>
                            <c:when test="${empty peminjamanAktif}">
                                <div class="empty-state" style="padding:2rem 1rem">
                                    <h3>Belum ada peminjaman aktif</h3>
                                    <p>Telusuri katalog dan ajukan peminjaman pertama Anda.</p>
                                    <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/mahasiswa/katalog">Buka Katalog</a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="p" items="${peminjamanAktif}">
                                    <div class="flex-between" style="padding:.8rem 0;border-bottom:1px dashed var(--line)">
                                        <div>
                                            <strong>${p.kodePeminjaman}</strong>
                                            <div class="small muted">
                                                ${p.totalBuku} buku · jatuh tempo ${f:date(p.tanggalJatuhTempo, 'dd MMM yyyy')}
                                                <c:if test="${p.terlambat}"><span class="badge badge-danger">Terlambat ${p.terlambatHari} hari</span></c:if>
                                            </div>
                                        </div>
                                        <span class="badge ${f:badge(p.statusPeminjaman)}">${f:status(p.statusPeminjaman)}</span>
                                    </div>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </section>

                <section class="panel">
                    <div class="card-header"><h3>Kategori</h3></div>
                    <div class="card-body">
                        <div class="flex flex-wrap gap-1">
                            <c:forEach var="k" items="${kategoriList}">
                                <a class="chip" href="${pageContext.request.contextPath}/mahasiswa/katalog?kategori=${k.idKategori}">${k.namaKategori}</a>
                            </c:forEach>
                        </div>
                        <hr class="divider">
                        <p class="small muted mb-1">Jam layanan</p>
                        <p class="mb-0"><strong>${pengaturan.jam_buka} – ${pengaturan.jam_tutup} WIB</strong><br><span class="small muted">Senin – Jumat</span></p>
                    </div>
                </section>
            </div>

            <section class="mt-3">
                <div class="section-head">
                    <div>
                        <h2>Buku populer</h2>
                        <p class="muted">Paling banyak dipinjam di perpustakaan.</p>
                    </div>
                    <a class="small" href="${pageContext.request.contextPath}/mahasiswa/katalog">Lihat katalog</a>
                </div>
                <c:set var="detailBase" value="/mahasiswa/buku"/>
                <c:set var="bukuList" value="${bukuPopuler}"/>
                <%@ include file="/WEB-INF/views/components/book-grid.jsp" %>
            </section>

            <section class="panel mt-3">
                <div class="card-header"><h3>Riwayat Terakhir</h3></div>
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>Kode</th><th>Tanggal</th><th>Jatuh Tempo</th><th>Buku</th><th>Status</th></tr></thead>
                        <tbody>
                        <c:forEach var="p" items="${riwayat}">
                            <tr>
                                <td data-label="Kode"><strong>${p.kodePeminjaman}</strong></td>
                                <td data-label="Tanggal">${f:date(p.tanggalPinjam, 'dd MMM yyyy')}</td>
                                <td data-label="Jatuh Tempo">${f:date(p.tanggalJatuhTempo, 'dd MMM yyyy')}</td>
                                <td data-label="Buku">${p.totalBuku}</td>
                                <td data-label="Status"><span class="badge ${f:badge(p.statusPeminjaman)}">${f:status(p.statusPeminjaman)}</span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty riwayat}">
                            <tr><td colspan="5" class="text-center muted" style="padding:1.5rem">Belum ada riwayat peminjaman.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </section>
        </div>
    </main>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
