<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="f" uri="http://pustaka.kampus/functions" %>
<c:set var="pageTitle" value="Daftar Anggota"/>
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
            <p class="quote">Satu kartu anggota, akses ke seluruh koleksi dan ruang baca.</p>
            <small>Pendaftaran terbuka untuk mahasiswa internal dan eksternal</small>
        </div>
        <p class="small" style="color:#8fa79a">Data Anda disimpan aman dan hanya digunakan untuk layanan perpustakaan.</p>
    </aside>

    <main class="auth-main">
        <div class="auth-card" style="width:min(560px,100%)">
            <h1>Buat akun anggota</h1>
            <p class="sub">Lengkapi data berikut untuk mendaftar.</p>

            <%@ include file="/WEB-INF/views/components/flash.jsp" %>

            <form method="post" action="${pageContext.request.contextPath}/register" autocomplete="on">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                <div class="form-grid">
                    <div class="field">
                        <label for="nim">NIM <span style="color:var(--danger)">*</span></label>
                        <input class="input" id="nim" name="nim" type="text" value="${nim}" placeholder="2311510354" required maxlength="20">
                    </div>
                    <div class="field">
                        <label for="nama">Nama Lengkap <span style="color:var(--danger)">*</span></label>
                        <input class="input" id="nama" name="nama" type="text" value="${nama}" placeholder="Nama sesuai KTM" required maxlength="100">
                    </div>

                    <div class="field span-2">
                        <label for="jenis">Universitas <span style="color:var(--danger)">*</span></label>
                        <select class="select" id="jenis" name="jenis" required>
                            <option value="INTERNAL" ${jenis == 'INTERNAL' or empty jenis ? 'selected' : ''}>Universitas Budi Luhur</option>
                            <option value="EKSTERNAL" ${jenis == 'EKSTERNAL' ? 'selected' : ''}>Universitas Lain</option>
                        </select>
                    </div>

                    <div class="field span-2" id="fieldUniversitasLain" style="${jenis == 'EKSTERNAL' ? '' : 'display:none'}">
                        <label for="universitas_lain">Nama Universitas <span style="color:var(--danger)">*</span></label>
                        <input class="input" id="universitas_lain" name="universitas_lain" type="text"
                               value="${universitasLain}" placeholder="Contoh: Universitas Indonesia" maxlength="150">
                        <div class="field-hint">Mahasiswa universitas lain dapat membaca di tempat, tanpa hak meminjam.</div>
                    </div>

                    <div class="field">
                        <label for="program_studi">Program Studi</label>
                        <input class="input" id="program_studi" name="program_studi" type="text" value="${programStudi}" maxlength="100">
                    </div>
                    <div class="field">
                        <label for="fakultas">Fakultas</label>
                        <input class="input" id="fakultas" name="fakultas" type="text" value="${fakultas}" maxlength="100">
                    </div>

                    <div class="field">
                        <label for="email">Email</label>
                        <input class="input" id="email" name="email" type="email" value="${email}" placeholder="nama@email.com" maxlength="120">
                    </div>
                    <div class="field">
                        <label for="telepon">Nomor Telepon</label>
                        <input class="input" id="telepon" name="telepon" type="text" value="${telepon}" placeholder="08xxxxxxxxxx" maxlength="20">
                    </div>

                    <div class="field">
                        <label for="password">Password <span style="color:var(--danger)">*</span></label>
                        <input class="input" id="password" name="password" type="password" required minlength="8">
                        <div class="field-hint">Minimal 8 karakter, mengandung huruf dan angka.</div>
                    </div>
                    <div class="field">
                        <label for="confirm">Konfirmasi Password <span style="color:var(--danger)">*</span></label>
                        <input class="input" id="confirm" name="confirm" type="password" required minlength="8">
                    </div>
                </div>

                <button class="btn btn-primary btn-lg btn-block" type="submit">Daftar Sekarang</button>
            </form>

            <p class="auth-alt">Sudah punya akun? <a href="${pageContext.request.contextPath}/login"><strong>Masuk di sini</strong></a></p>
        </div>
    </main>
</div>

<script>
    (function () {
        var jenis = document.getElementById('jenis');
        var wrap = document.getElementById('fieldUniversitasLain');
        var input = document.getElementById('universitas_lain');
        function sync() {
            var eksternal = jenis.value === 'EKSTERNAL';
            wrap.style.display = eksternal ? '' : 'none';
            input.required = eksternal;
        }
        jenis.addEventListener('change', sync);
        sync();
    })();
</script>
</body>
</html>
