<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Petugas"/>
<c:set var="active" value="petugas"/>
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
                    <h1>Manajemen Petugas</h1>
                    <p>${totalData} akun petugas dan administrator.</p>
                </div>
            </div>

            <div class="grid-2" style="grid-template-columns:360px minmax(0,1fr)">
                <section class="panel">
                    <div class="card-header"><h3>${empty editPetugas ? 'Tambah Petugas' : 'Edit Petugas'}</h3></div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/admin/petugas/simpan">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <c:if test="${not empty editPetugas}"><input type="hidden" name="id" value="${editPetugas.idPetugas}"></c:if>
                            <div class="field">
                                <label>Nama Lengkap</label>
                                <input class="input" name="nama" type="text" value="${editPetugas.namaPetugas}" required maxlength="100">
                            </div>
                            <div class="field">
                                <label>Email</label>
                                <input class="input" name="email" type="email" value="${editPetugas.emailPetugas}" maxlength="100">
                            </div>
                            <div class="field">
                                <label>Role</label>
                                <select class="select" name="role">
                                    <option value="PETUGAS" ${editPetugas.rolePetugas == 'PETUGAS' ? 'selected' : ''}>Petugas</option>
                                    <option value="ADMIN" ${editPetugas.rolePetugas == 'ADMIN' ? 'selected' : ''}>Administrator</option>
                                </select>
                            </div>
                            <c:choose>
                                <c:when test="${empty editPetugas}">
                                    <div class="field">
                                        <label>Password Awal</label>
                                        <input class="input" name="password" type="password" required minlength="8">
                                        <div class="field-hint">Minimal 8 karakter. Pengguna wajib mengganti saat login pertama.</div>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="field">
                                        <label>Status</label>
                                        <select class="select" name="status">
                                            <option value="AKTIF" ${editPetugas.statusPetugas == 'AKTIF' ? 'selected' : ''}>Aktif</option>
                                            <option value="NONAKTIF" ${editPetugas.statusPetugas == 'NONAKTIF' ? 'selected' : ''}>Nonaktif</option>
                                        </select>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                            <button class="btn btn-primary btn-block" type="submit">${empty editPetugas ? 'Tambah Petugas' : 'Simpan Perubahan'}</button>
                            <c:if test="${not empty editPetugas}">
                                <a class="btn btn-ghost btn-block mt-1" href="${pageContext.request.contextPath}/admin/petugas">Batal edit</a>
                            </c:if>
                        </form>
                    </div>
                </section>

                <section class="panel">
                    <div class="card-header">
                        <h3>Daftar Petugas</h3>
                        <form method="get" action="${pageContext.request.contextPath}/admin/petugas" class="flex gap-1">
                            <input class="input" style="width:180px" type="search" name="q" value="${q}" placeholder="Cari nama…">
                            <button class="btn btn-outline btn-sm" type="submit">Cari</button>
                        </form>
                    </div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>ID</th><th>Nama</th><th>Role</th><th>Status</th><th class="text-right">Aksi</th></tr></thead>
                            <tbody>
                            <c:forEach var="p" items="${petugasList}">
                                <tr>
                                    <td data-label="ID"><span class="kbd">${p.idPetugas}</span></td>
                                    <td data-label="Nama">
                                        <span class="title-cell">${p.namaPetugas}</span>
                                        <span class="sub">${empty p.emailPetugas ? '-' : p.emailPetugas}</span>
                                    </td>
                                    <td data-label="Role"><span class="badge ${p.admin ? 'badge-accent' : 'badge-neutral'}">${p.admin ? 'Administrator' : 'Petugas'}</span></td>
                                    <td data-label="Status"><span class="badge ${f:badge(p.statusPetugas)}">${f:status(p.statusPetugas)}</span></td>
                                    <td data-label="Aksi">
                                        <div class="table-actions">
                                            <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/petugas?edit=${p.idPetugas}">Edit</a>
                                        </div>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/petugas/reset" class="flex gap-1 mt-1" data-confirm="Reset password petugas ini?">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${p.idPetugas}">
                                            <input class="input" style="width:130px;padding:.35rem .5rem;font-size:.75rem" name="password_baru" type="text" placeholder="Password baru">
                                            <button class="btn btn-ghost btn-sm" type="submit">Reset</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty petugasList}">
                                <tr><td colspan="5"><div class="empty-state"><h3>Belum ada petugas</h3><p>Tambahkan akun petugas pertama.</p></div></td></tr>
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
