<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Dashboard"/>
<c:set var="active" value="dashboard"/>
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

            <section class="hello">
                <h1>Selamat datang, ${currentUser.nama}.</h1>
                <p>Berikut ringkasan aktivitas perpustakaan hari ini. Kelola koleksi dan layanan dari satu tempat.</p>
                <div class="hello-actions">
                    <a class="btn btn-accent btn-sm" href="${pageContext.request.contextPath}/admin/buku/form">Tambah Buku</a>
                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/peminjaman?status=MENUNGGU_PERSETUJUAN">Tinjau Peminjaman</a>
                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/pengembalian?status=MENUNGGU_KONFIRMASI">Proses Pengembalian</a>
                </div>
            </section>

            <div class="stat-strip">
                <div class="stat">
                    <span class="k">Menunggu Persetujuan</span>
                    <span class="v">${menungguPeminjaman}</span>
                    <span class="h">Pengajuan peminjaman baru</span>
                </div>
                <div class="stat">
                    <span class="k">Peminjaman Aktif</span>
                    <span class="v">${peminjamanAktif}</span>
                    <span class="h">Disetujui, dipinjam, dan terlambat</span>
                </div>
                <div class="stat ${menungguPengembalian > 0 ? 'alert-stat' : ''}">
                    <span class="k">Menunggu Konfirmasi</span>
                    <span class="v">${menungguPengembalian}</span>
                    <span class="h">Pengembalian perlu diperiksa</span>
                </div>
                <div class="stat">
                    <span class="k">Judul Koleksi</span>
                    <span class="v">${totalBuku}</span>
                    <span class="h">Total judul di katalog</span>
                </div>
            </div>

            <div class="quick-grid mb-3">
                <a class="quick" href="${pageContext.request.contextPath}/admin/buku">
                    <span class="ic"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H19v18H6.5A2.5 2.5 0 0 1 4 18.5z"/><path d="M8 3v18"/></svg></span>
                    <span><strong>Katalog Buku</strong><span>Telusuri dan kelola koleksi</span></span>
                </a>
                <a class="quick" href="${pageContext.request.contextPath}/admin/kategori">
                    <span class="ic"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M20 13l-7 7-9-9V4h7z"/><circle cx="7.5" cy="7.5" r="1.2"/></svg></span>
                    <span><strong>Kategori Buku</strong><span>Kelompokkan koleksi</span></span>
                </a>
                <a class="quick" href="${pageContext.request.contextPath}/admin/buku/form">
                    <span class="ic"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M12 5v14M5 12h14"/></svg></span>
                    <span><strong>Tambah Buku</strong><span>Daftarkan koleksi baru</span></span>
                </a>
                <a class="quick" href="${pageContext.request.contextPath}/admin/peminjaman">
                    <span class="ic"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M4 6h11a3 3 0 0 1 3 3v9"/><path d="M7 6V4h11a3 3 0 0 1 3 3v9h-3"/><path d="M4 6v10a2 2 0 0 0 2 2h9"/></svg></span>
                    <span><strong>Peminjaman</strong><span>Setujui dan serahkan buku</span></span>
                </a>
                <a class="quick" href="${pageContext.request.contextPath}/admin/pengembalian">
                    <span class="ic"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M3 12a9 9 0 1 0 3-6.7"/><path d="M3 4v5h5"/></svg></span>
                    <span><strong>Pengembalian</strong><span>Periksa dan konfirmasi</span></span>
                </a>
                <a class="quick" href="${pageContext.request.contextPath}/admin/laporan">
                    <span class="ic"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M4 20V4M4 20h16"/><rect x="8" y="11" width="3" height="6"/><rect x="13" y="7" width="3" height="10"/></svg></span>
                    <span><strong>Laporan</strong><span>Statistik dan tren</span></span>
                </a>
            </div>

            <div class="grid-2">
                <section class="panel">
                    <div class="card-header">
                        <h3>Aktivitas Terbaru</h3>
                        <span class="chip">${aktivitas.size()} catatan</span>
                    </div>
                    <div class="card-body">
                        <c:choose>
                            <c:when test="${empty aktivitas}">
                                <p class="muted mb-0">Belum ada aktivitas tercatat.</p>
                            </c:when>
                            <c:otherwise>
                                <ul class="activity">
                                    <c:forEach var="log" items="${aktivitas}">
                                        <li>
                                            <span class="dot"></span>
                                            <div class="body">
                                                <p>${log.deskripsi}</p>
                                                <time>${f:datetime(log.createdAt, 'dd MMM yyyy · HH:mm')} · ${empty log.namaAktor ? log.aktorTipe : log.namaAktor}</time>
                                            </div>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </section>

                <section class="panel">
                    <div class="card-header">
                        <h3>Peminjaman Terbaru</h3>
                        <a class="small" href="${pageContext.request.contextPath}/admin/peminjaman">Lihat semua</a>
                    </div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>Kode</th><th>Anggota</th><th>Status</th></tr></thead>
                            <tbody>
                            <c:forEach var="p" items="${peminjamanTerbaru}">
                                <tr>
                                    <td data-label="Kode"><a href="${pageContext.request.contextPath}/admin/peminjaman?id=${p.idPeminjaman}"><strong>${p.kodePeminjaman}</strong></a></td>
                                    <td data-label="Anggota">${p.namaAnggota}<span class="sub">${p.nim}</span></td>
                                    <td data-label="Status"><span class="badge ${f:badge(p.statusPeminjaman)}">${f:status(p.statusPeminjaman)}</span></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty peminjamanTerbaru}">
                                <tr><td colspan="3" class="text-center muted" style="padding:2rem">Belum ada peminjaman.</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </section>
            </div>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
