<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Beranda"/>
<!DOCTYPE html>
<html lang="id">
<head>
    <%@ include file="/WEB-INF/views/components/head.jsp" %>
</head>
<body>
<div class="public-shell">
    <header class="top-nav">
        <div class="container">
            <a class="brand" href="${pageContext.request.contextPath}/beranda">
                <span class="brand-mark">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6">
                        <path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H19v18H6.5A2.5 2.5 0 0 1 4 18.5z"/>
                        <path d="M8 3v18M12 7h4M12 11h4"/>
                    </svg>
                </span>
                <span class="brand-text"><strong>Pustaka</strong><span>Kampus</span></span>
            </a>
            <nav class="nav-links">
                <a href="#layanan">Layanan</a>
                <a href="#koleksi">Koleksi</a>
                <a href="#jam">Jam Operasional</a>
                <a href="${pageContext.request.contextPath}/katalog">Katalog</a>
            </nav>
            <div class="nav-actions">
                <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/login">Masuk</a>
                <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/register">Daftar</a>
                <button class="btn btn-ghost btn-icon nav-toggle" type="button" data-nav-toggle aria-label="Menu">
                    <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
                </button>
            </div>
        </div>
    </header>

    <main class="public-main">
        <section class="hero">
            <div class="container">
                <div class="hero-grid">
                    <div>
                        <span class="eyebrow">Perpustakaan Universitas Budi Luhur</span>
                        <h1>Tempat ide tumbuh,<br><em>pengetahuan</em> berpijak.</h1>
                        <p class="lead">Telusuri ribuan koleksi, ajukan peminjaman, dan kelola bacaan Anda dalam satu ruang yang tenang dan terorganisir.</p>

                        <form class="hero-search" method="get" action="${pageContext.request.contextPath}/katalog" role="search">
                            <input class="input" type="search" name="q" placeholder="Cari judul, penulis, atau subjek…" aria-label="Cari buku">
                            <button class="btn btn-primary" type="submit">Telusuri</button>
                        </form>

                        <div class="hero-stats">
                            <div class="st"><b>${totalJudul}</b><span>Judul Koleksi</span></div>
                            <div class="st"><b>${totalStok}</b><span>Eksemplar</span></div>
                            <div class="st"><b>${totalAnggota}</b><span>Anggota</span></div>
                        </div>
                    </div>
                    <div class="hero-visual" aria-hidden="true">
                        <div class="stack-book b1">KOLEKSI</div>
                        <div class="stack-book b2">LITERASI</div>
                        <div class="stack-book b3">RISET</div>
                        <span class="orb orb-1"></span>
                    </div>
                </div>
            </div>
        </section>

        <section class="section alt" id="koleksi">
            <div class="container">
                <div class="section-head">
                    <div>
                        <span class="eyebrow">Pilihan Pustakawan</span>
                        <h2>Buku yang layak dibaca</h2>
                        <p>Koleksi pilihan dari berbagai bidang ilmu.</p>
                    </div>
                    <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/katalog">Lihat semua</a>
                </div>
                <c:set var="detailBase" value="/buku"/>
                <c:set var="bukuList" value="${bukuPilihan}"/>
                <%@ include file="/WEB-INF/views/components/book-grid.jsp" %>
            </div>
        </section>

        <section class="section" id="layanan">
            <div class="container">
                <div class="section-head">
                    <div>
                        <span class="eyebrow">Layanan</span>
                        <h2>Lebih dari sekadar rak buku</h2>
                        <p>Fasilitas yang mendukung perkuliahan dan penelitian Anda.</p>
                    </div>
                </div>
                <div class="service-grid">
                    <div class="service">
                        <span class="ic"><svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H19v18H6.5A2.5 2.5 0 0 1 4 18.5z"/><path d="M8 3v18"/></svg></span>
                        <h3>Peminjaman Buku</h3>
                        <p>Mahasiswa Universitas Budi Luhur dapat meminjam hingga 3 buku selama 7 hari melalui pengajuan daring.</p>
                    </div>
                    <div class="service">
                        <span class="ic"><svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M3 6h18v12H3z"/><path d="M7 10h6M7 14h4"/></svg></span>
                        <h3>Ruang Baca</h3>
                        <p>Ruang baca yang tenang dengan pencahayaan alami, cocok untuk belajar mandiri maupun diskusi kelompok kecil.</p>
                    </div>
                    <div class="service">
                        <span class="ic"><svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.6"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg></span>
                        <h3>Akses Mahasiswa Eksternal</h3>
                        <p>Mahasiswa universitas lain dapat mendaftar untuk memperoleh izin masuk dan membaca koleksi di tempat.</p>
                    </div>
                </div>
            </div>
        </section>

        <section class="section alt" id="jam">
            <div class="container">
                <div class="hours-panel">
                    <div>
                        <span class="eyebrow">Kunjungan</span>
                        <h2>Jam operasional</h2>
                        <p class="muted">Pastikan Anda datang pada waktu yang tepat. Layanan peminjaman dan pengembalian tutup 30 menit sebelum perpustakaan ditutup.</p>
                        <div class="info-box mt-2">
                            <strong>Alamat</strong>
                            ${pengaturan.alamat}
                        </div>
                    </div>
                    <div class="hours-card">
                        <div class="hours-row"><span>Senin – Jumat</span><strong>${pengaturan.jam_buka} – ${pengaturan.jam_tutup} WIB</strong></div>
                        <div class="hours-row"><span>Sabtu</span><strong>Tutup</strong></div>
                        <div class="hours-row"><span>Minggu &amp; Libur Nasional</span><strong>Tutup</strong></div>
                        <div class="hours-row"><span>Telepon</span><strong>${pengaturan.telepon}</strong></div>
                        <div class="hours-row"><span>Email</span><strong>${pengaturan.email}</strong></div>
                    </div>
                </div>
            </div>
        </section>
    </main>

    <%@ include file="/WEB-INF/views/components/public-footer.jsp" %>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
