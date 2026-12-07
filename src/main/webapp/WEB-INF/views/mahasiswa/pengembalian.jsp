<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Pengembalian Saya"/>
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
                    <h1>Pengembalian Saya</h1>
                    <p>${totalData} pengajuan pengembalian.</p>
                </div>
            </div>

            <c:forEach var="g" items="${pengembalianList}">
                <section class="panel mb-2">
                    <div class="card-header">
                        <div>
                            <h3 style="margin-bottom:.15rem">${g.kodePengembalian}</h3>
                            <span class="small muted">Peminjaman ${g.kodePeminjaman} · diajukan ${f:datetime(g.tanggalPengajuan, 'dd MMM yyyy HH:mm')}</span>
                        </div>
                        <span class="badge ${f:badge(g.statusPengembalian)}">${f:status(g.statusPengembalian)}</span>
                    </div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>Buku</th><th>Diajukan</th><th>Diterima</th><th>Kondisi</th></tr></thead>
                            <tbody>
                            <c:forEach var="d" items="${g.details}">
                                <tr>
                                    <td data-label="Buku"><span class="title-cell">${d.judulBuku}</span><span class="sub">${d.kodeBuku}</span></td>
                                    <td data-label="Diajukan">${d.jumlahDiajukan}</td>
                                    <td data-label="Diterima">${d.jumlahDiterima}</td>
                                    <td data-label="Kondisi"><span class="badge ${f:badge(d.kondisi)}">${f:status(d.kondisi)}</span></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-body" style="border-top:1px solid var(--line)">
                        <div class="flex-between flex-wrap">
                            <span class="small muted">
                                <c:choose>
                                    <c:when test="${g.menunggu}">Menunggu pemeriksaan petugas. Stok belum diperbarui.</c:when>
                                    <c:when test="${g.statusPengembalian == 'DITOLAK'}">Pengembalian ditolak. ${empty g.catatan ? '' : g.catatan}</c:when>
                                    <c:otherwise>Dikonfirmasi ${f:datetime(g.tanggalKonfirmasi, 'dd MMM yyyy HH:mm')} · ${g.totalDiterima} buku diterima.</c:otherwise>
                                </c:choose>
                            </span>
                            <c:if test="${g.denda.signum() > 0}">
                                <span class="badge badge-warning">Denda ${f:rupiah(g.denda)} · ${f:status(g.statusPembayaranDenda)}</span>
                            </c:if>
                        </div>
                    </div>
                </section>
            </c:forEach>

            <c:if test="${empty pengembalianList}">
                <div class="panel">
                    <div class="empty-state">
                        <h3>Belum ada pengajuan pengembalian</h3>
                        <p>Ajukan pengembalian dari halaman peminjaman Anda.</p>
                        <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/mahasiswa/peminjaman">Lihat Peminjaman</a>
                    </div>
                </div>
            </c:if>

            <c:if test="${totalPage > 1}">
                <div class="pagination" style="border:0">
                    <span class="small muted">Halaman ${page} dari ${totalPage}</span>
                    <div class="pages">
                        <c:url var="prev" value="/mahasiswa/pengembalian"><c:param name="page" value="${page-1}"/></c:url>
                        <a class="${page <= 1 ? 'disabled' : ''}" href="${prev}">&lsaquo;</a>
                        <c:forEach begin="1" end="${totalPage}" var="i">
                            <c:url var="purl" value="/mahasiswa/pengembalian"><c:param name="page" value="${i}"/></c:url>
                            <a class="${i == page ? 'active' : ''}" href="${purl}">${i}</a>
                        </c:forEach>
                        <c:url var="next" value="/mahasiswa/pengembalian"><c:param name="page" value="${page+1}"/></c:url>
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
