<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Katalog Buku"/>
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
            <nav class="nav-links">
                <a href="${pageContext.request.contextPath}/beranda">Beranda</a>
                <a href="${pageContext.request.contextPath}/katalog">Katalog</a>
                <a href="${pageContext.request.contextPath}/beranda#layanan">Layanan</a>
                <a href="${pageContext.request.contextPath}/beranda#jam">Jam Operasional</a>
            </nav>
            <div class="nav-actions">
                <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/login">Masuk</a>
                <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/register">Daftar</a>
            </div>
        </div>
    </header>

    <main class="public-main">
        <section class="section" style="padding-bottom:1.5rem">
            <div class="container">
                <span class="eyebrow">Katalog</span>
                <h1 style="font-size:2.4rem">Temukan bacaan berikutnya</h1>
                <p class="muted">${totalData} koleksi tersedia dalam katalog perpustakaan.</p>

                <form class="toolbar mt-3" method="get" action="${pageContext.request.contextPath}/katalog">
                    <input class="input search" type="search" name="q" value="${q}" placeholder="Cari judul, penulis, atau penerbit…">
                    <select class="select" name="kategori">
                        <option value="">Semua kategori</option>
                        <c:forEach var="k" items="${kategoriList}">
                            <option value="${k.idKategori}" ${kategoriDipilih == k.idKategori ? 'selected' : ''}>${k.namaKategori}</option>
                        </c:forEach>
                    </select>
                    <button class="btn btn-primary" type="submit">Terapkan</button>
                    <c:if test="${not empty q or not empty kategoriDipilih}">
                        <a class="btn btn-ghost" href="${pageContext.request.contextPath}/katalog">Reset</a>
                    </c:if>
                </form>
            </div>
        </section>

        <section style="padding-bottom:4rem">
            <div class="container">
                <c:set var="detailBase" value="/buku"/>
                <%@ include file="/WEB-INF/views/components/book-grid.jsp" %>

                <c:if test="${totalPage > 1}">
                    <div class="pagination" style="border:0">
                        <span class="small muted">Halaman ${page} dari ${totalPage}</span>
                        <div class="pages">
                            <c:url var="prev" value="/katalog"><c:param name="page" value="${page-1}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                            <a class="${page <= 1 ? 'disabled' : ''}" href="${prev}">&lsaquo;</a>
                            <c:forEach begin="1" end="${totalPage}" var="p">
                                <c:url var="pageUrl" value="/katalog"><c:param name="page" value="${p}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                                <a class="${p == page ? 'active' : ''}" href="${pageUrl}">${p}</a>
                            </c:forEach>
                            <c:url var="next" value="/katalog"><c:param name="page" value="${page+1}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                            <a class="${page >= totalPage ? 'disabled' : ''}" href="${next}">&rsaquo;</a>
                        </div>
                    </div>
                </c:if>
            </div>
        </section>
    </main>

    <%@ include file="/WEB-INF/views/components/public-footer.jsp" %>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
