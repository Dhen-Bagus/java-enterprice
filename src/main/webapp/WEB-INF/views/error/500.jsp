<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Terjadi Kesalahan · Pustaka Kampus</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
<div class="public-shell" style="display:grid;place-items:center;min-height:100vh">
    <div class="text-center" style="max-width:520px;padding:2rem">
        <span class="eyebrow">500</span>
        <h1>Terjadi kesalahan pada server</h1>
        <p class="muted">Permintaan Anda tidak dapat diproses. Silakan coba lagi beberapa saat lagi.</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/beranda">Kembali ke beranda</a>
    </div>
</div>
</body>
</html>
