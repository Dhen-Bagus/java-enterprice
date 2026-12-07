<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Ganti Password"/>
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
            <p class="quote">Keamanan akun Anda adalah prioritas kami.</p>
            <small>Gunakan password yang kuat dan tidak digunakan di layanan lain</small>
        </div>
        <p class="small" style="color:#8fa79a">ID ${currentUser.id} · ${currentUser.nama}</p>
    </aside>

    <main class="auth-main">
        <div class="auth-card">
            <h1>Ganti password</h1>
            <p class="sub">${wajib ? 'Demi keamanan, Anda wajib mengganti password sebelum melanjutkan.' : 'Perbarui password akun Anda secara berkala.'}</p>

            <c:if test="${wajib}">
                <div class="alert alert-warning"><span>Password awal bersifat sementara. Buat password baru yang hanya Anda ketahui.</span></div>
            </c:if>

            <%@ include file="/WEB-INF/views/components/flash.jsp" %>

            <form method="post" action="${pageContext.request.contextPath}/akun/password">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <div class="field">
                    <label for="password_lama">Password Lama</label>
                    <input class="input" id="password_lama" name="password_lama" type="password" required autofocus>
                </div>
                <div class="field">
                    <label for="password_baru">Password Baru</label>
                    <input class="input" id="password_baru" name="password_baru" type="password" required minlength="8">
                    <div class="field-hint">Minimal 8 karakter, mengandung huruf dan angka.</div>
                </div>
                <div class="field">
                    <label for="confirm">Konfirmasi Password Baru</label>
                    <input class="input" id="confirm" name="confirm" type="password" required minlength="8">
                </div>
                <button class="btn btn-primary btn-lg btn-block" type="submit">Simpan Password Baru</button>
            </form>

            <c:if test="${not wajib}">
                <p class="auth-alt"><a href="${pageContext.request.contextPath}${currentUser.admin ? '/admin/dashboard' : (currentUser.petugas ? '/admin/dashboard' : '/mahasiswa/dashboard')}">&larr; Kembali ke dashboard</a></p>
            </c:if>
        </div>
    </main>
</div>
</body>
</html>
