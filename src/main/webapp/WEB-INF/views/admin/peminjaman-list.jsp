<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Peminjaman"/>
<c:set var="active" value="peminjaman"/>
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
                    <h1>Peminjaman</h1>
                    <p>${totalData} transaksi sesuai filter.</p>
                </div>
            </div>

            <div class="tabs">
                <a class="${empty statusDipilih ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/peminjaman">Semua</a>
                <a class="${statusDipilih == 'MENUNGGU_PERSETUJUAN' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/peminjaman?status=MENUNGGU_PERSETUJUAN">Menunggu</a>
                <a class="${statusDipilih == 'DISETUJUI' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/peminjaman?status=DISETUJUI">Disetujui</a>
                <a class="${statusDipilih == 'DIPINJAM' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/peminjaman?status=DIPINJAM">Dipinjam</a>
                <a class="${statusDipilih == 'TERLAMBAT' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/peminjaman?status=TERLAMBAT">Terlambat</a>
                <a class="${statusDipilih == 'SELESAI' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/peminjaman?status=SELESAI">Selesai</a>
            </div>

            <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/peminjaman">
                <c:if test="${not empty statusDipilih}"><input type="hidden" name="status" value="${statusDipilih}"></c:if>
                <input class="input search" type="search" name="q" value="${q}" placeholder="Cari kode, nama, atau NIM…">
                <button class="btn btn-outline" type="submit">Cari</button>
            </form>

            <div class="panel">
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>Kode</th><th>Anggota</th><th>Tanggal</th><th>Jatuh Tempo</th><th>Status</th><th class="text-right">Aksi</th></tr></thead>
                        <tbody>
                        <c:forEach var="p" items="${peminjamanList}">
                            <tr>
                                <td data-label="Kode"><a href="${pageContext.request.contextPath}/admin/peminjaman?id=${p.idPeminjaman}"><strong>${p.kodePeminjaman}</strong></a></td>
                                <td data-label="Anggota">
                                    <span class="title-cell">${p.namaAnggota}</span>
                                    <span class="sub">${p.nim} · ${p.universitas}</span>
                                </td>
                                <td data-label="Tanggal"><span class="small">${f:date(p.tanggalPinjam, 'dd MMM yyyy')}</span></td>
                                <td data-label="Jatuh Tempo">
                                    <span class="small ${p.terlambat ? 'badge badge-danger' : ''}">${f:date(p.tanggalJatuhTempo, 'dd MMM yyyy')}</span>
                                </td>
                                <td data-label="Status"><span class="badge ${f:badge(p.statusPeminjaman)}">${f:status(p.statusPeminjaman)}</span></td>
                                <td data-label="Aksi"><div class="table-actions"><a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/peminjaman?id=${p.idPeminjaman}">Proses</a></div></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty peminjamanList}">
                            <tr><td colspan="6"><div class="empty-state"><h3>Tidak ada data</h3><p>Belum ada peminjaman pada filter ini.</p></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
                <c:if test="${totalPage > 1}">
                    <div class="pagination">
                        <span class="small muted">Halaman ${page} dari ${totalPage}</span>
                        <div class="pages">
                            <c:url var="prev" value="/admin/peminjaman"><c:param name="page" value="${page-1}"/><c:param name="q" value="${q}"/><c:param name="status" value="${statusDipilih}"/></c:url>
                            <a class="${page <= 1 ? 'disabled' : ''}" href="${prev}">&lsaquo;</a>
                            <c:forEach begin="1" end="${totalPage}" var="i">
                                <c:url var="purl" value="/admin/peminjaman"><c:param name="page" value="${i}"/><c:param name="q" value="${q}"/><c:param name="status" value="${statusDipilih}"/></c:url>
                                <a class="${i == page ? 'active' : ''}" href="${purl}">${i}</a>
                            </c:forEach>
                            <c:url var="next" value="/admin/peminjaman"><c:param name="page" value="${page+1}"/><c:param name="q" value="${q}"/><c:param name="status" value="${statusDipilih}"/></c:url>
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
