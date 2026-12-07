<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Manajemen Buku"/>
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
                    <h1>Manajemen Buku</h1>
                    <p>${totalData} judul terdaftar dalam katalog perpustakaan.</p>
                </div>
                <div class="actions">
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/buku/form">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M12 5v14M5 12h14"/></svg>
                        Tambah Buku
                    </a>
                </div>
            </div>

            <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/buku">
                <input class="input search" type="search" name="q" value="${q}" placeholder="Cari judul, penulis, kode…">
                <select class="select" name="kategori" data-auto-submit>
                    <option value="">Semua kategori</option>
                    <c:forEach var="k" items="${kategoriList}">
                        <option value="${k.idKategori}" ${kategoriDipilih == k.idKategori ? 'selected' : ''}>${k.namaKategori}</option>
                    </c:forEach>
                </select>
                <button class="btn btn-outline" type="submit">Cari</button>
                <c:if test="${not empty q or not empty kategoriDipilih}">
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/buku">Reset</a>
                </c:if>
            </form>

            <div class="panel">
                <div class="table-wrap">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>Buku</th>
                            <th>Kategori</th>
                            <th>Stok</th>
                            <th>Rak</th>
                            <th class="text-right">Aksi</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="b" items="${bukuList}">
                            <tr>
                                <td data-label="Buku">
                                    <span class="title-cell">${b.judulBuku}</span>
                                    <span class="sub">${b.kodeBuku} · ${empty b.penulis ? '-' : b.penulis}</span>
                                </td>
                                <td data-label="Kategori">${b.kategoriNama}</td>
                                <td data-label="Stok">
                                    <span class="badge ${b.stokTersedia > 0 ? 'badge-success' : 'badge-danger'}">${b.stokTersedia} tersedia</span>
                                    <span class="sub">${b.stokTotal} total · ${b.stokDipinjam} dipinjam</span>
                                </td>
                                <td data-label="Rak">${empty b.lokasiRak ? '-' : b.lokasiRak}</td>
                                <td data-label="Aksi">
                                    <div class="table-actions">
                                        <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/buku?id=${b.idBuku}" target="_blank" rel="noopener">Lihat</a>
                                        <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/buku/form?id=${b.idBuku}">Edit</a>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/buku/hapus" data-confirm="Hapus buku ini? Tindakan ini tidak dapat dibatalkan.">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${b.idBuku}">
                                            <button class="btn btn-danger btn-sm" type="submit">Hapus</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty bukuList}">
                            <tr><td colspan="5">
                                <div class="empty-state">
                                    <h3>Tidak ada buku</h3>
                                    <p>Belum ada koleksi yang cocok. Tambahkan buku baru untuk memulai.</p>
                                </div>
                            </td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:if test="${totalPage > 1}">
                    <div class="pagination">
                        <span class="small muted">Halaman ${page} dari ${totalPage}</span>
                        <div class="pages">
                            <c:url var="prev" value="/admin/buku"><c:param name="page" value="${page-1}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                            <a class="${page <= 1 ? 'disabled' : ''}" href="${prev}">&lsaquo;</a>
                            <c:forEach begin="1" end="${totalPage}" var="i">
                                <c:url var="purl" value="/admin/buku"><c:param name="page" value="${i}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                                <a class="${i == page ? 'active' : ''}" href="${purl}">${i}</a>
                            </c:forEach>
                            <c:url var="next" value="/admin/buku"><c:param name="page" value="${page+1}"/><c:param name="q" value="${q}"/><c:param name="kategori" value="${kategoriDipilih}"/></c:url>
                            <a class="${page >= totalPage ? 'disabled' : ''}" href="${next}">&rsaquo;</a>
                        </div>
                    </div>
                </c:if>
            </div>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
