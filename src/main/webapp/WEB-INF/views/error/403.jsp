<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Akses Ditolak · Pustaka Kampus</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<div class="public-shell" style="display:grid;place-items:center;min-height:100vh">
    <div class="text-center" style="max-width:480px;padding:2rem">
        <span class="eyebrow">403</span>
        <h1>Akses ditolak</h1>
        <p class="muted">Anda tidak memiliki hak akses untuk halaman ini. Jika ini keliru, hubungi administrator.</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/beranda">Kembali ke beranda</a>
    </div>
</div>
</body>
</html>
