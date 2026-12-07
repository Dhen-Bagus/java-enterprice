<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Kategori"/>
<c:set var="active" value="kategori"/>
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
                    <h1>Kategori Buku</h1>
                    <p>Kelompokkan koleksi agar mudah ditelusuri.</p>
                </div>
            </div>

            <div class="grid-2" style="grid-template-columns:360px minmax(0,1fr)">
                <section class="panel">
                    <div class="card-header"><h3>${empty editKategori ? 'Tambah Kategori' : 'Edit Kategori'}</h3></div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/admin/kategori/simpan">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <c:if test="${not empty editKategori}"><input type="hidden" name="id" value="${editKategori.idKategori}"></c:if>
                            <div class="field">
                                <label for="nama_kategori">Nama Kategori</label>
                                <input class="input" id="nama_kategori" name="nama_kategori" type="text" value="${editKategori.namaKategori}" required maxlength="100">
                            </div>
                            <div class="field">
                                <label for="keterangan">Keterangan</label>
                                <textarea class="textarea" id="keterangan" name="keterangan" maxlength="500">${editKategori.keterangan}</textarea>
                            </div>
                            <button class="btn btn-primary btn-block" type="submit">${empty editKategori ? 'Simpan Kategori' : 'Simpan Perubahan'}</button>
                            <c:if test="${not empty editKategori}">
                                <a class="btn btn-ghost btn-block mt-1" href="${pageContext.request.contextPath}/admin/kategori">Batal edit</a>
                            </c:if>
                        </form>
                    </div>
                </section>

                <section class="panel">
                    <div class="card-header"><h3>Daftar Kategori</h3><span class="chip">${kategoriList.size()} kategori</span></div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>Nama</th><th>Keterangan</th><th>Buku</th><th class="text-right">Aksi</th></tr></thead>
                            <tbody>
                            <c:forEach var="k" items="${kategoriList}">
                                <tr>
                                    <td data-label="Nama"><span class="title-cell">${k.namaKategori}</span></td>
                                    <td data-label="Keterangan"><span class="small muted">${empty k.keterangan ? '-' : k.keterangan}</span></td>
                                    <td data-label="Buku"><span class="badge badge-neutral">${k.jumlahBuku} judul</span></td>
                                    <td data-label="Aksi">
                                        <div class="table-actions">
                                            <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/kategori?edit=${k.idKategori}">Edit</a>
                                            <form method="post" action="${pageContext.request.contextPath}/admin/kategori/hapus" data-confirm="Hapus kategori ini?">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${k.idKategori}">
                                                <button class="btn btn-danger btn-sm" type="submit" ${k.jumlahBuku > 0 ? 'disabled title="Masih memiliki buku"' : ''}>Hapus</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty kategoriList}">
                                <tr><td colspan="4"><div class="empty-state"><h3>Belum ada kategori</h3><p>Tambahkan kategori pertama.</p></div></td></tr>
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
