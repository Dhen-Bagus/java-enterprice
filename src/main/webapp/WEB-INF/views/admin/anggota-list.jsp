<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Anggota"/>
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
                    <h1>Anggota</h1>
                    <p>${totalData} anggota terdaftar — mahasiswa internal dan eksternal.</p>
                </div>
            </div>

            <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/anggota">
                <input class="input search" type="search" name="q" value="${q}" placeholder="Cari NIM, nama, atau universitas…">
                <select class="select" name="jenis" data-auto-submit>
                    <option value="">Semua jenis</option>
                    <option value="INTERNAL" ${jenisDipilih == 'INTERNAL' ? 'selected' : ''}>Mahasiswa Internal</option>
                    <option value="EKSTERNAL" ${jenisDipilih == 'EKSTERNAL' ? 'selected' : ''}>Mahasiswa Eksternal</option>
                </select>
                <button class="btn btn-outline" type="submit">Cari</button>
                <c:if test="${not empty q or not empty jenisDipilih}">
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/anggota">Reset</a>
                </c:if>
            </form>

            <div class="panel">
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>Anggota</th><th>Universitas</th><th>Jenis</th><th>Terdaftar</th><th>Status</th><th class="text-right">Aksi</th></tr></thead>
                        <tbody>
                        <c:forEach var="a" items="${anggotaList}">
                            <tr>
                                <td data-label="Anggota">
                                    <div class="flex-center">
                                        <span class="avatar">${f:initials(a.namaAnggota)}</span>
                                        <span>
                                            <span class="title-cell">${a.namaAnggota}</span>
                                            <span class="sub">${a.nim}</span>
                                        </span>
                                    </div>
                                </td>
                                <td data-label="Universitas"><span class="small">${a.universitas}</span></td>
                                <td data-label="Jenis"><span class="badge ${a.internal ? 'badge-info' : 'badge-neutral'}">${a.internal ? 'Internal' : 'Eksternal'}</span></td>
                                <td data-label="Terdaftar"><span class="small">${f:date(a.tanggalDaftar, 'dd MMM yyyy')}</span></td>
                                <td data-label="Status"><span class="badge ${f:badge(a.statusAnggota)}">${f:status(a.statusAnggota)}</span></td>
                                <td data-label="Aksi"><div class="table-actions"><a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/anggota/detail?id=${a.idAnggota}">Detail</a></div></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty anggotaList}">
                            <tr><td colspan="6"><div class="empty-state"><h3>Belum ada anggota</h3><p>Anggota akan muncul setelah mahasiswa mendaftar.</p></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
                <c:if test="${totalPage > 1}">
                    <div class="pagination">
                        <span class="small muted">Halaman ${page} dari ${totalPage}</span>
                        <div class="pages">
                            <c:url var="prev" value="/admin/anggota"><c:param name="page" value="${page-1}"/><c:param name="q" value="${q}"/><c:param name="jenis" value="${jenisDipilih}"/></c:url>
                            <a class="${page <= 1 ? 'disabled' : ''}" href="${prev}">&lsaquo;</a>
                            <c:forEach begin="1" end="${totalPage}" var="i">
                                <c:url var="purl" value="/admin/anggota"><c:param name="page" value="${i}"/><c:param name="q" value="${q}"/><c:param name="jenis" value="${jenisDipilih}"/></c:url>
                                <a class="${i == page ? 'active' : ''}" href="${purl}">${i}</a>
                            </c:forEach>
                            <c:url var="next" value="/admin/anggota"><c:param name="page" value="${page+1}"/><c:param name="q" value="${q}"/><c:param name="jenis" value="${jenisDipilih}"/></c:url>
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
