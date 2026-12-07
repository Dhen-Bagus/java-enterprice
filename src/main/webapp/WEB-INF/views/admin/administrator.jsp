<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Administrator"/>
<c:set var="active" value="administrator"/>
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
                    <h1>Akun Administrator</h1>
                    <p>${totalData} administrator dengan hak akses penuh.</p>
                </div>
            </div>

            <div class="grid-2" style="grid-template-columns:360px minmax(0,1fr)">
                <section class="panel">
                    <div class="card-header"><h3>${empty editAdmin ? 'Tambah Administrator' : 'Edit Administrator'}</h3></div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/admin/administrator/simpan">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <c:if test="${not empty editAdmin}"><input type="hidden" name="id" value="${editAdmin.idPetugas}"></c:if>
                            <div class="field">
                                <label>Nama Lengkap</label>
                                <input class="input" name="nama" type="text" value="${editAdmin.namaPetugas}" required maxlength="100">
                            </div>
                            <div class="field">
                                <label>Email</label>
                                <input class="input" name="email" type="email" value="${editAdmin.emailPetugas}" maxlength="100">
                            </div>
                            <c:choose>
                                <c:when test="${empty editAdmin}">
                                    <div class="field">
                                        <label>Password Awal</label>
                                        <input class="input" name="password" type="password" required minlength="8">
                                        <div class="field-hint">Administrator baru wajib mengganti password saat login pertama.</div>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="field">
                                        <label>Status</label>
                                        <select class="select" name="status">
                                            <option value="AKTIF" ${editAdmin.statusPetugas == 'AKTIF' ? 'selected' : ''}>Aktif</option>
                                            <option value="NONAKTIF" ${editAdmin.statusPetugas == 'NONAKTIF' ? 'selected' : ''}>Nonaktif</option>
                                        </select>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                            <button class="btn btn-primary btn-block" type="submit">${empty editAdmin ? 'Buat Administrator' : 'Simpan Perubahan'}</button>
                            <c:if test="${not empty editAdmin}">
                                <a class="btn btn-ghost btn-block mt-1" href="${pageContext.request.contextPath}/admin/administrator">Batal edit</a>
                            </c:if>
                        </form>
                    </div>
                </section>

                <section class="panel">
                    <div class="card-header"><h3>Daftar Administrator</h3></div>
                    <div class="table-wrap">
                        <table class="table">
                            <thead><tr><th>ID</th><th>Nama</th><th>Status</th><th>Login Terakhir</th><th class="text-right">Aksi</th></tr></thead>
                            <tbody>
                            <c:forEach var="p" items="${adminList}">
                                <tr>
                                    <td data-label="ID"><span class="kbd">${p.idPetugas}</span></td>
                                    <td data-label="Nama">
                                        <span class="title-cell">${p.namaPetugas}</span>
                                        <span class="sub">${empty p.emailPetugas ? '-' : p.emailPetugas}</span>
                                    </td>
                                    <td data-label="Status"><span class="badge ${f:badge(p.statusPetugas)}">${f:status(p.statusPetugas)}</span></td>
                                    <td data-label="Login"><span class="small muted">${empty p.lastLoginAt ? 'Belum pernah' : f:datetime(p.lastLoginAt, 'dd MMM yyyy HH:mm')}</span></td>
                                    <td data-label="Aksi">
                                        <div class="table-actions">
                                            <a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/administrator?edit=${p.idPetugas}">Edit</a>
                                        </div>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/administrator/reset" class="flex gap-1 mt-1" data-confirm="Reset password administrator ini?">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${p.idPetugas}">
                                            <input class="input" style="width:130px;padding:.35rem .5rem;font-size:.75rem" name="password_baru" type="text" placeholder="Password baru">
                                            <button class="btn btn-ghost btn-sm" type="submit">Reset</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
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
