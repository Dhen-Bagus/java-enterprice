<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Proses Pengembalian"/>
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
                    <h1>${pengembalian.kodePengembalian}</h1>
                    <p>Pengembalian untuk ${pengembalian.kodePeminjaman} · ${pengembalian.namaAnggota} (${pengembalian.nim})</p>
                </div>
                <div class="actions">
                    <span class="badge ${f:badge(pengembalian.statusPengembalian)}" style="font-size:.8rem;padding:.4rem .9rem">${f:status(pengembalian.statusPengembalian)}</span>
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/pengembalian">&larr; Kembali</a>
                </div>
            </div>

            <div class="grid-2" style="grid-template-columns:minmax(0,1.3fr) minmax(0,0.7fr)">
                <section class="panel">
                    <div class="card-header"><h3>Pemeriksaan Buku</h3><span class="chip">${pengembalian.totalDiajukan} diajukan</span></div>
                    <c:choose>
                        <c:when test="${pengembalian.menunggu}">
                            <form method="post" action="${pageContext.request.contextPath}/admin/pengembalian/konfirmasi">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${pengembalian.idPengembalian}">
                                <div class="table-wrap">
                                    <table class="table">
                                        <thead><tr><th>Buku</th><th>Diajukan</th><th>Diterima</th><th>Kondisi</th></tr></thead>
                                        <tbody>
                                        <c:forEach var="d" items="${pengembalian.details}">
                                            <tr>
                                                <td data-label="Buku">
                                                    <span class="title-cell">${d.judulBuku}</span>
                                                    <span class="sub">${d.kodeBuku}</span>
                                                </td>
                                                <td data-label="Diajukan"><strong>${d.jumlahDiajukan}</strong></td>
                                                <td data-label="Diterima">
                                                    <input class="input" style="width:90px" type="number"
                                                           name="diterima_${d.idDetailPengembalian}" min="0" max="${d.jumlahDiajukan}"
                                                           value="${d.jumlahDiajukan}" required>
                                                </td>
                                                <td data-label="Kondisi">
                                                    <select class="select" style="width:150px" name="kondisi_${d.idDetailPengembalian}">
                                                        <option value="BAIK">Baik</option>
                                                        <option value="RUSAK_RINGAN">Rusak Ringan</option>
                                                        <option value="RUSAK_BERAT">Rusak Berat</option>
                                                        <option value="HILANG">Hilang</option>
                                                    </select>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                                <div class="card-body">
                                    <div class="field">
                                        <label>Catatan Pemeriksaan</label>
                                        <textarea class="textarea" name="catatan" maxlength="500" placeholder="Opsional — kondisi khusus, denda, atau keterangan lain"></textarea>
                                    </div>
                                    <button class="btn btn-primary" type="submit">Konfirmasi Penerimaan &amp; Tambah Stok</button>
                                </div>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <div class="table-wrap">
                                <table class="table">
                                    <thead><tr><th>Buku</th><th>Diajukan</th><th>Diterima</th><th>Kondisi</th></tr></thead>
                                    <tbody>
                                    <c:forEach var="d" items="${pengembalian.details}">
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
                            <div class="card-body">
                                <div class="info-box">
                                    <strong>Pengembalian sudah diproses</strong>
                                    Dikonfirmasi ${empty pengembalian.tanggalKonfirmasi ? '-' : f:datetime(pengembalian.tanggalKonfirmasi, 'dd MMMM yyyy HH:mm')}.
                                    Stok telah diperbarui sesuai jumlah diterima.
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>

                <div>
                    <section class="panel mb-2">
                        <div class="card-header"><h3>Informasi</h3></div>
                        <div class="card-body">
                            <ul class="meta-list" style="margin:0">
                                <li><span>Jatuh Tempo</span><strong>${empty peminjaman ? '-' : f:date(peminjaman.tanggalJatuhTempo, 'dd MMMM yyyy')}</strong></li>
                                <li><span>Terlambat</span><strong>${pengembalian.keterlambatanHari} hari</strong></li>
                                <li><span>Denda</span><strong>${f:rupiah(pengembalian.denda)}</strong></li>
                                <li><span>Total Diterima</span><strong>${pengembalian.totalDiterima} buku</strong></li>
                            </ul>
                            <c:if test="${not empty pengembalian.catatan}">
                                <div class="info-box mt-2"><strong>Catatan</strong>${pengembalian.catatan}</div>
                            </c:if>
                        </div>
                    </section>

                    <c:if test="${pengembalian.menunggu}">
                        <section class="panel">
                            <div class="card-header"><h3>Tolak Pengembalian</h3></div>
                            <div class="card-body">
                                <p class="small muted">Penolakan tidak menambah stok. Mahasiswa dapat mengajukan ulang.</p>
                                <form method="post" action="${pageContext.request.contextPath}/admin/pengembalian/tolak" data-confirm="Tolak pengembalian ini?">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="id" value="${pengembalian.idPengembalian}">
                                    <div class="field">
                                        <label>Alasan</label>
                                        <textarea class="textarea" name="alasan" required maxlength="500"></textarea>
                                    </div>
                                    <button class="btn btn-danger btn-block" type="submit">Tolak</button>
                                </form>
                            </div>
                        </section>
                    </c:if>
                </div>
            </div>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
