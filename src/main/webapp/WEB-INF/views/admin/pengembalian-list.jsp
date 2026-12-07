<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Pengembalian"/>
<c:set var="active" value="pengembalian"/>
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
                    <h1>Pengembalian</h1>
                    <p>${totalData} transaksi pengembalian. ${jumlahMenunggu} menunggu konfirmasi.</p>
                </div>
            </div>

            <div class="tabs">
                <a class="${empty statusDipilih ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pengembalian">Semua</a>
                <a class="${statusDipilih == 'MENUNGGU_KONFIRMASI' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pengembalian?status=MENUNGGU_KONFIRMASI">Menunggu Konfirmasi</a>
                <a class="${statusDipilih == 'DITERIMA' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pengembalian?status=DITERIMA">Diterima</a>
                <a class="${statusDipilih == 'SEBAGIAN_DIKEMBALIKAN' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pengembalian?status=SEBAGIAN_DIKEMBALIKAN">Sebagian</a>
                <a class="${statusDipilih == 'SELESAI' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pengembalian?status=SELESAI">Selesai</a>
                <a class="${statusDipilih == 'DITOLAK' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pengembalian?status=DITOLAK">Ditolak</a>
            </div>

            <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/pengembalian">
                <c:if test="${not empty statusDipilih}"><input type="hidden" name="status" value="${statusDipilih}"></c:if>
                <input class="input search" type="search" name="q" value="${q}" placeholder="Cari kode, nama, atau NIM…">
                <button class="btn btn-outline" type="submit">Cari</button>
            </form>

            <div class="panel">
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>Kode</th><th>Peminjaman</th><th>Anggota</th><th>Diajukan</th><th>Buku</th><th>Status</th><th class="text-right">Aksi</th></tr></thead>
                        <tbody>
                        <c:forEach var="g" items="${pengembalianList}">
                            <tr>
                                <td data-label="Kode"><strong>${g.kodePengembalian}</strong></td>
                                <td data-label="Peminjaman"><a href="${pageContext.request.contextPath}/admin/peminjaman?id=${g.idPeminjaman}">${g.kodePeminjaman}</a></td>
                                <td data-label="Anggota">
                                    <span class="title-cell">${g.namaAnggota}</span>
                                    <span class="sub">${g.nim}</span>
                                </td>
                                <td data-label="Diajukan"><span class="small">${f:datetime(g.tanggalPengajuan, 'dd MMM yyyy HH:mm')}</span></td>
                                <td data-label="Buku"><span class="chip">${g.totalDiajukan} diajukan</span></td>
                                <td data-label="Status"><span class="badge ${f:badge(g.statusPengembalian)}">${f:status(g.statusPengembalian)}</span></td>
                                <td data-label="Aksi">
                                    <div class="table-actions">
                                        <c:choose>
                                            <c:when test="${g.menunggu}">
                                                <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/admin/pengembalian/proses?id=${g.idPengembalian}">Periksa</a>
                                            </c:when>
                                            <c:otherwise>
                                                <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/pengembalian/proses?id=${g.idPengembalian}">Detail</a>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty pengembalianList}">
                            <tr><td colspan="7"><div class="empty-state"><h3>Tidak ada pengembalian</h3><p>Belum ada pengajuan pengembalian pada filter ini.</p></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
                <c:if test="${totalPage > 1}">
                    <div class="pagination">
                        <span class="small muted">Halaman ${page} dari ${totalPage}</span>
                        <div class="pages">
                            <c:url var="prev" value="/admin/pengembalian"><c:param name="page" value="${page-1}"/><c:param name="q" value="${q}"/><c:param name="status" value="${statusDipilih}"/></c:url>
                            <a class="${page <= 1 ? 'disabled' : ''}" href="${prev}">&lsaquo;</a>
                            <c:forEach begin="1" end="${totalPage}" var="i">
                                <c:url var="purl" value="/admin/pengembalian"><c:param name="page" value="${i}"/><c:param name="q" value="${q}"/><c:param name="status" value="${statusDipilih}"/></c:url>
                                <a class="${i == page ? 'active' : ''}" href="${purl}">${i}</a>
                            </c:forEach>
                            <c:url var="next" value="/admin/pengembalian"><c:param name="page" value="${page+1}"/><c:param name="q" value="${q}"/><c:param name="status" value="${statusDipilih}"/></c:url>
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
