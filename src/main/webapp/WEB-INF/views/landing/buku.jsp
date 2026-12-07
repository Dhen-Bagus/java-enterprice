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
    <header class="top-nav">
        <div class="container">
            <a class="brand" href="${pageContext.request.contextPath}/beranda">
                <span class="brand-mark">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H19v18H6.5A2.5 2.5 0 0 1 4 18.5z"/><path d="M8 3v18M12 7h4M12 11h4"/></svg>
                </span>
                <span class="brand-text"><strong>Pustaka</strong><span>Kampus</span></span>
            </a>
            <div class="nav-actions">
                <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/katalog">Kembali ke katalog</a>
                <c:choose>
                    <c:when test="${empty currentUser}">
                        <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/login">Masuk</a>
                    </c:when>
                    <c:otherwise>
                        <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/mahasiswa/dashboard">Dashboard</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </header>

    <main class="public-main">
        <section class="section">
            <div class="container">
                <div class="detail-grid">
                    <div class="detail-cover cover-${buku.idBuku % 5}">
                        <span class="initials">${buku.inisial}</span>
                    </div>
                    <div>
                        <span class="eyebrow">${buku.kategoriNama}</span>
                        <h1 style="font-size:2.3rem">${buku.judulBuku}</h1>
                        <p class="muted" style="font-size:1rem">${empty buku.penulis ? 'Penulis tidak tercatat' : buku.penulis}</p>

                        <ul class="meta-list mt-2">
                            <li><span>Kode Buku</span><strong>${buku.kodeBuku}</strong></li>
                            <li><span>Penerbit</span><strong>${empty buku.penerbit ? '-' : buku.penerbit}</strong></li>
                            <li><span>Tahun Terbit</span><strong>${empty buku.tahunTerbit ? '-' : buku.tahunTerbit}</strong></li>
                            <li><span>ISBN</span><strong>${empty buku.isbn ? '-' : buku.isbn}</strong></li>
                            <li><span>Lokasi Rak</span><strong>${empty buku.lokasiRak ? '-' : buku.lokasiRak}</strong></li>
                            <li><span>Ketersediaan</span><strong>${buku.stokTersedia} dari ${buku.stokTotal} eksemplar</strong></li>
                        </ul>

                        <c:choose>
                            <c:when test="${buku.stokTersedia > 0}">
                                <div class="info-box mb-2"><strong>Tersedia untuk dipinjam</strong>
                                    Mahasiswa Universitas Budi Luhur dapat mengajukan peminjaman melalui dashboard setelah masuk.
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="alert alert-warning"><span>Seluruh eksemplar buku ini sedang dipinjam. Silakan periksa kembali nanti.</span></div>
                            </c:otherwise>
                        </c:choose>

                        <c:choose>
                            <c:when test="${empty currentUser}">
                                <a class="btn btn-primary" href="${pageContext.request.contextPath}/login?next=/buku?id=${buku.idBuku}">Masuk untuk meminjam</a>
                            </c:when>
                            <c:when test="${currentUser.internal}">
                                <a class="btn btn-primary" href="${pageContext.request.contextPath}/mahasiswa/buku?id=${buku.idBuku}">Ajukan Peminjaman</a>
                            </c:when>
                            <c:otherwise>
                                <div class="alert alert-info"><span>Sebagai mahasiswa universitas lain, Anda dapat membaca buku ini di perpustakaan. Peminjaman untuk dibawa pulang hanya tersedia bagi mahasiswa Universitas Budi Luhur.</span></div>
                            </c:otherwise>
                        </c:choose>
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
