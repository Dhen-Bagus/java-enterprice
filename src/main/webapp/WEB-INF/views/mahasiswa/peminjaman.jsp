<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Peminjaman Saya"/>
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
                    <h1>Peminjaman Saya</h1>
                    <p>${totalData} transaksi peminjaman.</p>
                </div>
            </div>

            <div class="tabs">
                <a class="${empty statusDipilih ? 'active' : ''}" href="${pageContext.request.contextPath}/mahasiswa/peminjaman">Semua</a>
                <a class="${statusDipilih == 'AKTIF' ? 'active' : ''}" href="${pageContext.request.contextPath}/mahasiswa/peminjaman?status=AKTIF">Aktif</a>
                <a class="${statusDipilih == 'MENUNGGU_PERSETUJUAN' ? 'active' : ''}" href="${pageContext.request.contextPath}/mahasiswa/peminjaman?status=MENUNGGU_PERSETUJUAN">Menunggu</a>
                <a class="${statusDipilih == 'SELESAI' ? 'active' : ''}" href="${pageContext.request.contextPath}/mahasiswa/peminjaman?status=SELESAI">Selesai</a>
                <a class="${statusDipilih == 'DITOLAK' ? 'active' : ''}" href="${pageContext.request.contextPath}/mahasiswa/peminjaman?status=DITOLAK">Ditolak</a>
            </div>

            <c:forEach var="p" items="${peminjamanList}">
                <section class="panel mb-2">
                    <div class="card-header">
                        <div>
                            <h3 style="margin-bottom:.15rem">${p.kodePeminjaman}</h3>
                            <span class="small muted">Diajukan ${f:datetime(p.tanggalPengajuan, 'dd MMM yyyy HH:mm')}</span>
                        </div>
                        <div class="flex gap-1" style="align-items:center">
                            <c:if test="${p.terlambat}"><span class="badge badge-danger">Terlambat ${p.terlambatHari} hari</span></c:if>
                            <span class="badge ${f:badge(p.statusPeminjaman)}">${f:status(p.statusPeminjaman)}</span>
                        </div>
                    </div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>Buku</th><th>Dipinjam</th><th>Dikembalikan</th><th>Sisa</th><th>Status</th></tr></thead>
                            <tbody>
                            <c:forEach var="d" items="${p.details}">
                                <tr>
                                    <td data-label="Buku"><span class="title-cell">${d.judulBuku}</span><span class="sub">${d.kodeBuku}</span></td>
                                    <td data-label="Dipinjam">${d.jumlahPinjam}</td>
                                    <td data-label="Dikembalikan">${d.jumlahKembali}</td>
                                    <td data-label="Sisa"><strong>${d.sisa}</strong></td>
                                    <td data-label="Status"><span class="badge ${f:badge(d.statusDetail)}">${f:status(d.statusDetail)}</span></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-body" style="border-top:1px solid var(--line)">
                        <div class="flex-between flex-wrap">
                            <span class="small muted">Jatuh tempo: <strong>${f:date(p.tanggalJatuhTempo, 'dd MMMM yyyy')}</strong></span>
                            <c:choose>
                                <c:when test="${p.statusPeminjaman == 'MENUNGGU_PERSETUJUAN'}">
                                    <span class="badge badge-warning">Menunggu persetujuan petugas</span>
                                </c:when>
                                <c:when test="${p.statusPeminjaman == 'DITOLAK'}">
                                    <span class="small" style="color:var(--danger)">Alasan: ${p.alasanPenolakan}</span>
                                </c:when>
                                <c:when test="${p.statusPeminjaman == 'DISETUJUI'}">
                                    <span class="badge badge-info">Silakan ambil buku di perpustakaan</span>
                                </c:when>
                                <c:when test="${p.sisaBuku > 0}">
                                    <details>
                                        <summary class="btn btn-outline btn-sm" style="display:inline-flex;list-style:none;cursor:pointer">Ajukan Pengembalian</summary>
                                        <form method="post" action="${pageContext.request.contextPath}/mahasiswa/pengembalian" class="mt-2" style="min-width:320px">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id_peminjaman" value="${p.idPeminjaman}">
                                            <table class="table">
                                                <thead><tr><th>Buku</th><th>Sisa</th><th>Kembalikan</th></tr></thead>
                                                <tbody>
                                                <c:forEach var="d" items="${p.details}">
                                                    <c:if test="${d.sisa > 0}">
                                                        <tr>
                                                            <td><span class="small">${d.judulBuku}</span></td>
                                                            <td>${d.sisa}</td>
                                                            <td><input class="input" style="width:80px" type="number" name="qty_${d.idDetail}" min="0" max="${d.sisa}" value="0"></td>
                                                        </tr>
                                                    </c:if>
                                                </c:forEach>
                                                </tbody>
                                            </table>
                                            <div class="field">
                                                <label>Catatan</label>
                                                <input class="input" name="catatan" type="text" maxlength="300" placeholder="Opsional">
                                            </div>
                                            <button class="btn btn-primary btn-sm" type="submit">Kirim Pengajuan</button>
                                        </form>
                                    </details>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-success">Seluruh buku telah dikembalikan</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </section>
            </c:forEach>

            <c:if test="${empty peminjamanList}">
                <div class="panel">
                    <div class="empty-state">
                        <h3>Belum ada peminjaman</h3>
                        <p>Mulai dengan menelusuri katalog koleksi perpustakaan.</p>
                        <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/mahasiswa/katalog">Buka Katalog</a>
                    </div>
                </div>
            </c:if>

            <c:if test="${totalPage > 1}">
                <div class="pagination" style="border:0">
                    <span class="small muted">Halaman ${page} dari ${totalPage}</span>
                    <div class="pages">
                        <c:url var="prev" value="/mahasiswa/peminjaman"><c:param name="page" value="${page-1}"/><c:param name="status" value="${statusDipilih}"/></c:url>
                        <a class="${page <= 1 ? 'disabled' : ''}" href="${prev}">&lsaquo;</a>
                        <c:forEach begin="1" end="${totalPage}" var="i">
                            <c:url var="purl" value="/mahasiswa/peminjaman"><c:param name="page" value="${i}"/><c:param name="status" value="${statusDipilih}"/></c:url>
                            <a class="${i == page ? 'active' : ''}" href="${purl}">${i}</a>
                        </c:forEach>
                        <c:url var="next" value="/mahasiswa/peminjaman"><c:param name="page" value="${page+1}"/><c:param name="status" value="${statusDipilih}"/></c:url>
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
