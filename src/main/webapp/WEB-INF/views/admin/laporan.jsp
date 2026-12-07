<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Laporan"/>
<c:set var="active" value="laporan"/>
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
                    <h1>Laporan Perpustakaan</h1>
                    <p>Statistik koleksi, anggota, dan tren peminjaman.</p>
                </div>
                <div class="actions">
                    <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/laporan/export?format=xlsx">Ekspor Excel</a>
                    <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/laporan/export?format=pdf">Ekspor PDF</a>
                </div>
            </div>

            <div class="report-stats">
                <div class="report-stat"><div class="k">Total Judul</div><div class="v">${ringkasan.totalBuku}</div></div>
                <div class="report-stat"><div class="k">Total Eksemplar</div><div class="v">${ringkasan.totalStok}</div></div>
                <div class="report-stat"><div class="k">Stok Tersedia</div><div class="v">${ringkasan.stokTersedia}</div></div>
                <div class="report-stat"><div class="k">Buku Dipinjam</div><div class="v">${ringkasan.bukuDipinjam}</div></div>
                <div class="report-stat"><div class="k">Total Anggota</div><div class="v">${ringkasan.totalAnggota}</div></div>
                <div class="report-stat"><div class="k">Internal</div><div class="v">${ringkasan.internal}</div></div>
                <div class="report-stat"><div class="k">Eksternal</div><div class="v">${ringkasan.eksternal}</div></div>
                <div class="report-stat"><div class="k">Petugas</div><div class="v">${ringkasan.totalPetugas}</div></div>
                <div class="report-stat"><div class="k">Total Peminjaman</div><div class="v">${ringkasan.totalPeminjaman}</div></div>
                <div class="report-stat"><div class="k">Aktif</div><div class="v">${ringkasan.peminjamanAktif}</div></div>
                <div class="report-stat"><div class="k">Selesai</div><div class="v">${ringkasan.peminjamanSelesai}</div></div>
                <div class="report-stat"><div class="k">Terlambat</div><div class="v" style="color:var(--gold)">${ringkasan.peminjamanTerlambat}</div></div>
            </div>

            <div class="grid-2 mb-3">
                <section class="panel chart-card">
                    <div class="card-header" style="padding:0 0 1rem;border:0"><h3>Tren Peminjaman 6 Bulan</h3></div>
                    <div class="chart-box"><canvas id="chartTren"></canvas></div>
                </section>
                <section class="panel chart-card">
                    <div class="card-header" style="padding:0 0 1rem;border:0"><h3>Distribusi Kategori</h3></div>
                    <div class="chart-box"><canvas id="chartKategori"></canvas></div>
                </section>
            </div>

            <div class="grid-2">
                <section class="panel">
                    <div class="card-header"><h3>Buku Paling Populer</h3></div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>Judul</th><th>Penulis</th><th>Dipinjam</th></tr></thead>
                            <tbody>
                            <c:forEach var="b" items="${populer}">
                                <tr>
                                    <td data-label="Judul"><span class="title-cell">${b.judul}</span></td>
                                    <td data-label="Penulis"><span class="small muted">${empty b.penulis ? '-' : b.penulis}</span></td>
                                    <td data-label="Dipinjam"><span class="badge badge-info">${b.jumlah}×</span></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty populer}">
                                <tr><td colspan="3" class="text-center muted" style="padding:1.5rem">Belum ada data peminjaman.</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </section>

                <section class="panel">
                    <div class="card-header"><h3>Kategori Buku</h3></div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>Kategori</th><th>Judul</th><th>Stok</th></tr></thead>
                            <tbody>
                            <c:forEach var="k" items="${kategori}">
                                <tr>
                                    <td data-label="Kategori"><span class="title-cell">${k.kategori}</span></td>
                                    <td data-label="Judul">${k.jumlahBuku}</td>
                                    <td data-label="Stok">${k.totalStok}</td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </section>
            </div>

            <section class="panel mt-3">
                <div class="card-header"><h3>Riwayat Transaksi Terbaru</h3><span class="chip">${ringkasan.totalDenda > 0 ? 'Denda tercatat' : 'Tanpa denda'}</span></div>
                <div class="table-wrap">
                    <table class="table">
                        <thead><tr><th>Kode</th><th>Anggota</th><th>NIM</th><th>Tanggal</th><th>Jatuh Tempo</th><th>Judul</th><th>Status</th></tr></thead>
                        <tbody>
                        <c:forEach var="t" items="${transaksi}">
                            <tr>
                                <td data-label="Kode"><strong>${t.kode}</strong></td>
                                <td data-label="Anggota">${t.nama}</td>
                                <td data-label="NIM">${t.nim}</td>
                                <td data-label="Tanggal"><span class="small">${f:date(t.tanggal, 'dd MMM yyyy')}</span></td>
                                <td data-label="Jatuh Tempo"><span class="small">${f:date(t.jatuhTempo, 'dd MMM yyyy')}</span></td>
                                <td data-label="Judul">${t.jumlahJudul}</td>
                                <td data-label="Status"><span class="badge ${f:badge(t.status)}">${f:status(t.status)}</span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty transaksi}">
                            <tr><td colspan="7"><div class="empty-state"><h3>Belum ada transaksi</h3><p>Data akan muncul setelah peminjaman pertama.</p></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </section>
        </main>
    </div>
</div>

<script src="${pageContext.request.contextPath}/assets/js/chart.umd.min.js"></script>
<script>
    (function () {
        var forest = '#143a2f', sage = '#7fa38f', gold = '#b28b54', ivory = '#f7f4ec';
        Chart.defaults.font.family = "'Segoe UI', system-ui, sans-serif";
        Chart.defaults.color = '#6d7772';

        var trenLabels = [<c:forEach var="t" items="${tren}" varStatus="s">"${f:js(t.bulan)}"<c:if test="${not s.last}">,</c:if></c:forEach>];
        var trenData = [<c:forEach var="t" items="${tren}" varStatus="s">${t.jumlah}<c:if test="${not s.last}">,</c:if></c:forEach>];

        new Chart(document.getElementById('chartTren'), {
            type: 'line',
            data: {
                labels: trenLabels,
                datasets: [{
                    label: 'Peminjaman',
                    data: trenData,
                    borderColor: forest,
                    backgroundColor: 'rgba(20, 58, 47, .08)',
                    fill: true,
                    tension: .35,
                    pointBackgroundColor: sage,
                    pointBorderColor: forest,
                    pointRadius: 4
                }]
            },
            options: {
                responsive: true, maintainAspectRatio: false,
                animation: false,
                plugins: { legend: { display: false } },
                scales: {
                    y: { beginAtZero: true, ticks: { precision: 0 }, grid: { color: 'rgba(0,0,0,.05)' } },
                    x: { grid: { display: false } }
                }
            }
        });

        var katLabels = [<c:forEach var="k" items="${kategori}" varStatus="s">"${f:js(k.kategori)}"<c:if test="${not s.last}">,</c:if></c:forEach>];
        var katData = [<c:forEach var="k" items="${kategori}" varStatus="s">${k.jumlahBuku}<c:if test="${not s.last}">,</c:if></c:forEach>];

        new Chart(document.getElementById('chartKategori'), {
            type: 'doughnut',
            data: {
                labels: katLabels,
                datasets: [{
                    data: katData,
                    backgroundColor: ['#143a2f', '#2c6b52', '#7fa38f', '#b28b54', '#345b6e', '#96b5a2'],
                    borderColor: ivory,
                    borderWidth: 3
                }]
            },
            options: {
                responsive: true, maintainAspectRatio: false,
                animation: false,
                cutout: '62%',
                plugins: {
                    legend: { position: 'bottom', labels: { boxWidth: 10, padding: 14 } }
                }
            }
        });
    })();
</script>
</body>
</html>
