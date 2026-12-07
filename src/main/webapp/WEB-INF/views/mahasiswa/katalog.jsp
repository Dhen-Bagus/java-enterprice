<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Katalog"/>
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
                    <h1>Katalog Buku</h1>
                    <p>${totalData} koleksi tersedia untuk ditelusuri.</p>
                </div>
            </div>

            <form class="toolbar" method="get" action="${pageContext.request.contextPath}/mahasiswa/katalog">
                <input class="input search" type="search" name="q" value="${q}" placeholder="Cari judul, penulis, atau penerbit…">
                <select class="select" name="kategori" data-auto-submit>
                    <option value="">Semua kategori</option>
                    <c:forEach var="k" items="${kategoriList}">
                        <option value="${k.idKategori}" ${kategoriDipilih == k.idKategori ? 'selected' : ''}>${k.namaKategori}</option>
                    </c:forEach>
                </select>
                <button class="btn btn-primary" type="submit">Terapkan</button>
                <c:if test="${not empty q or not empty kategoriDipilih}">
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/mahasiswa/katalog">Reset</a>
                </c:if>
            </form>

            <c:set var="detailBase" value="/mahasiswa/buku"/>
            <%@ include file="/WEB-INF/views/components/book-grid.jsp" %>

            <c:if test="${totalPage > 1}">
                <div class="pagination" style="border:0">
                    <span class="small muted">Halaman ${page} dari ${totalPage}</span>
                    <div class="pages">
                        <c:url var="prev" value="/mahasiswa/katalog"><c:param name="page" value="${page-1}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                        <a class="${page <= 1 ? 'disabled' : ''}" href="${prev}">&lsaquo;</a>
                        <c:forEach begin="1" end="${totalPage}" var="i">
                            <c:url var="purl" value="/mahasiswa/katalog"><c:param name="page" value="${i}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                            <a class="${i == page ? 'active' : ''}" href="${purl}">${i}</a>
                        </c:forEach>
                        <c:url var="next" value="/mahasiswa/katalog"><c:param name="page" value="${page+1}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                        <a class="${page >= totalPage ? 'disabled' : ''}" href="${next}">&rsaquo;</a>
                    </div>
                </div>
            </c:if>
        </div>
    </main>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
