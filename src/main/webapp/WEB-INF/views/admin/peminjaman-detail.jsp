<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Detail Peminjaman"/>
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
                    <h1>${peminjaman.kodePeminjaman}</h1>
                    <p>Diajukan ${f:datetime(peminjaman.tanggalPengajuan, 'dd MMMM yyyy HH:mm')}</p>
                </div>
                <div class="actions">
                    <span class="badge ${f:badge(peminjaman.statusPeminjaman)}" style="font-size:.8rem;padding:.4rem .9rem">${f:status(peminjaman.statusPeminjaman)}</span>
                    <a class="btn btn-ghost" href="${pageContext.request.contextPath}/admin/peminjaman">&larr; Kembali</a>
                </div>
            </div>

            <div class="grid-2" style="grid-template-columns:minmax(0,1.2fr) minmax(0,0.8fr)">
                <section class="panel">
                    <div class="card-header"><h3>Rincian Buku</h3><span class="chip">${peminjaman.totalBuku} buku</span></div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>Judul</th><th>Dipinjam</th><th>Kembali</th><th>Sisa</th><th>Status</th></tr></thead>
                            <tbody>
                            <c:forEach var="d" items="${peminjaman.details}">
                                <tr>
                                    <td data-label="Judul">
                                        <span class="title-cell">${d.judulBuku}</span>
                                        <span class="sub">${d.kodeBuku}</span>
                                    </td>
                                    <td data-label="Dipinjam">${d.jumlahPinjam}</td>
                                    <td data-label="Kembali">${d.jumlahKembali}</td>
                                    <td data-label="Sisa"><strong>${d.sisa}</strong></td>
                                    <td data-label="Status"><span class="badge ${f:badge(d.statusDetail)}">${f:status(d.statusDetail)}</span></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-body" style="border-top:1px solid var(--line)">
                        <div class="meta-list" style="margin:0">
                            <li><span>Tanggal Pinjam</span><strong>${f:date(peminjaman.tanggalPinjam, 'dd MMMM yyyy')}</strong></li>
                            <li><span>Jatuh Tempo</span><strong class="${peminjaman.terlambat ? 'badge badge-danger' : ''}">${f:date(peminjaman.tanggalJatuhTempo, 'dd MMMM yyyy')}</strong></li>
                            <li><span>Total Buku</span><strong>${peminjaman.totalBuku} eksemplar</strong></li>
                            <c:if test="${not empty peminjaman.catatan}">
                                <li><span>Catatan</span><strong>${peminjaman.catatan}</strong></li>
                            </c:if>
                            <c:if test="${not empty peminjaman.alasanPenolakan}">
                                <li><span>Alasan Ditolak</span><strong>${peminjaman.alasanPenolakan}</strong></li>
                            </c:if>
                        </div>
                    </div>
                </section>

                <div>
                    <section class="panel mb-2">
                        <div class="card-header"><h3>Pemohon</h3></div>
                        <div class="card-body">
                            <div class="flex-center mb-2">
                                <span class="avatar avatar-lg">${f:initials(peminjaman.namaAnggota)}</span>
                                <div>
                                    <strong>${peminjaman.namaAnggota}</strong>
                                    <div class="small muted">${peminjaman.nim}</div>
                                    <div class="small muted">${peminjaman.universitas}</div>
                                </div>
                            </div>
                            <a class="btn btn-outline btn-sm btn-block" href="${pageContext.request.contextPath}/admin/anggota/detail?id=${peminjaman.idAnggota}">Lihat Profil Anggota</a>
                        </div>
                    </section>

                    <section class="panel">
                        <div class="card-header"><h3>Tindakan</h3></div>
                        <div class="card-body">
                            <c:choose>
                                <c:when test="${peminjaman.statusPeminjaman == 'MENUNGGU_PERSETUJUAN'}">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/peminjaman/aksi" class="mb-2">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${peminjaman.idPeminjaman}">
                                        <input type="hidden" name="aksi" value="setujui">
                                        <button class="btn btn-primary btn-block" type="submit">Setujui Peminjaman</button>
                                    </form>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/peminjaman/aksi" data-confirm="Tolak peminjaman ini?">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${peminjaman.idPeminjaman}">
                                        <input type="hidden" name="aksi" value="tolak">
                                        <div class="field">
                                            <label>Alasan Penolakan</label>
                                            <textarea class="textarea" name="alasan" required maxlength="500" placeholder="Contoh: stok tidak mencukupi"></textarea>
                                        </div>
                                        <button class="btn btn-danger btn-block" type="submit">Tolak Peminjaman</button>
                                    </form>
                                </c:when>
                                <c:when test="${peminjaman.statusPeminjaman == 'DISETUJUI'}">
                                    <div class="alert alert-info"><span>Peminjaman sudah disetujui. Serahkan buku kepada mahasiswa untuk mengurangi stok dan mengubah status menjadi Dipinjam.</span></div>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/peminjaman/aksi" data-confirm="Serahkan ${peminjaman.totalBuku} buku? Stok akan berkurang.">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="id" value="${peminjaman.idPeminjaman}">
                                        <input type="hidden" name="aksi" value="serahkan">
                                        <button class="btn btn-accent btn-block" type="submit">Serahkan Buku</button>
                                    </form>
                                </c:when>
                                <c:when test="${peminjaman.statusPeminjaman == 'DIPINJAM' or peminjaman.statusPeminjaman == 'TERLAMBAT' or peminjaman.statusPeminjaman == 'SEBAGIAN_DIKEMBALIKAN'}">
                                    <p class="muted small">Peminjaman sedang berjalan. Proses pengembalian dilakukan pada menu Pengembalian setelah mahasiswa mengajukan.</p>
                                    <a class="btn btn-outline btn-block" href="${pageContext.request.contextPath}/admin/pengembalian">Menu Pengembalian</a>
                                </c:when>
                                <c:otherwise>
                                    <p class="muted small mb-0">Tidak ada tindakan yang diperlukan untuk status ini.</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </section>
                </div>
            </div>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
