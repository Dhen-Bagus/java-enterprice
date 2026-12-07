<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Pengaturan"/>
<c:set var="active" value="pengaturan"/>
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
                    <h1>Pengaturan</h1>
                    <p>Konfigurasi identitas perpustakaan dan aturan layanan.</p>
                </div>
            </div>

            <form method="post" action="${pageContext.request.contextPath}/admin/pengaturan">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <div class="grid-2">
                    <section class="panel">
                        <div class="card-header"><h3>Identitas &amp; Layanan</h3></div>
                        <div class="card-body">
                            <c:forEach var="p" items="${pengaturanRows}">
                                <c:if test="${p.namaPengaturan == 'nama_perpustakaan' or p.namaPengaturan == 'universitas' or p.namaPengaturan == 'alamat' or p.namaPengaturan == 'telepon' or p.namaPengaturan == 'email' or p.namaPengaturan == 'jam_buka' or p.namaPengaturan == 'jam_tutup' or p.namaPengaturan == 'hari_libur'}">
                                    <div class="field">
                                        <label for="${p.namaPengaturan}">${p.keterangan}</label>
                                        <input class="input" id="${p.namaPengaturan}" name="${p.namaPengaturan}" type="text" value="${p.nilai}" maxlength="255">
                                    </div>
                                </c:if>
                            </c:forEach>
                        </div>
                    </section>

                    <section class="panel">
                        <div class="card-header"><h3>Aturan Peminjaman</h3></div>
                        <div class="card-body">
                            <c:forEach var="p" items="${pengaturanRows}">
                                <c:if test="${p.namaPengaturan == 'lama_pinjam_hari' or p.namaPengaturan == 'maks_pinjam_buku' or p.namaPengaturan == 'denda_per_hari' or p.namaPengaturan == 'denda_maksimal'}">
                                    <div class="field">
                                        <label for="${p.namaPengaturan}">${p.keterangan}</label>
                                        <input class="input" id="${p.namaPengaturan}" name="${p.namaPengaturan}" type="number" min="0" value="${p.nilai}">
                                    </div>
                                </c:if>
                            </c:forEach>
                            <div class="info-box">
                                <strong>Catatan</strong>
                                Perubahan aturan berlaku untuk pengajuan baru. Peminjaman yang sudah berjalan tidak diubah otomatis.
                            </div>
                        </div>
                    </section>
                </div>

                <div class="mt-3">
                    <button class="btn btn-primary" type="submit">Simpan Pengaturan</button>
                </div>
            </form>
        </main>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
