<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Masuk"/>
<!DOCTYPE html>
<html lang="id">
<head>
    <%@ include file="/WEB-INF/views/components/head.jsp" %>
</head>
<body>
<div class="auth-shell">
    <aside class="auth-aside">
        <a class="brand" href="${pageContext.request.contextPath}/beranda" style="color:#f2f1e8">
            <span class="brand-mark" style="background:rgba(255,255,255,.12)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6"><path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H19v18H6.5A2.5 2.5 0 0 1 4 18.5z"/><path d="M8 3v18M12 7h4M12 11h4"/></svg>
            </span>
            <span class="brand-text"><strong style="color:#f2f1e8">Pustaka</strong><span style="color:#93a99a">Kampus</span></span>
        </a>
        <div>
            <p class="quote">“Membaca adalah perjalanan yang tidak pernah kehabisan tujuan.”</p>
            <small>Pustaka Kampus · Universitas Budi Luhur</small>
        </div>
        <p class="small" style="color:#8fa79a">Sistem Informasi Perpustakaan Kampus</p>
    </aside>

    <main class="auth-main">
        <div class="auth-card">
            <h1>Selamat datang kembali</h1>
            <p class="sub">Masuk untuk melanjutkan aktivitas literasi Anda.</p>

            <%@ include file="/WEB-INF/views/components/flash.jsp" %>

            <form method="post" action="${pageContext.request.contextPath}/login" autocomplete="on">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${not empty next}"><input type="hidden" name="next" value="${next}"></c:if>

                <div class="field">
                    <label for="identifier">ID Petugas / NIM</label>
                    <input class="input" id="identifier" name="identifier" type="text"
                           value="${identifier}" placeholder="Contoh: 1 atau 2311510354" required autofocus>
                    <div class="field-hint">Administrator dan petugas menggunakan ID petugas. Mahasiswa menggunakan NIM.</div>
                </div>

                <div class="field">
                    <label for="password">Password</label>
                    <div style="position:relative">
                        <input class="input" id="password" name="password" type="password" placeholder="Masukkan password" required>
                    </div>
                </div>

                <button class="btn btn-primary btn-lg btn-block" type="submit">Masuk ke Pustaka</button>
            </form>

            <p class="auth-alt">Belum memiliki akun? <a href="${pageContext.request.contextPath}/register"><strong>Daftar sebagai mahasiswa</strong></a></p>
            <p class="auth-alt"><a href="${pageContext.request.contextPath}/beranda">&larr; Kembali ke beranda</a></p>
        </div>
    </main>
</div>
</body>
</html>
