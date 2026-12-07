<aside class="sidebar" id="sidebar">
    <a class="brand" href="${pageContext.request.contextPath}/admin/dashboard">
        <span class="brand-mark">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6">
                <path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H19v18H6.5A2.5 2.5 0 0 1 4 18.5z"/>
                <path d="M8 3v18M12 7h4M12 11h4"/>
            </svg>
        </span>
        <span class="brand-text"><strong>Pustaka</strong><span>Kampus</span></span>
    </a>
    <div class="sidebar-role">
        <span class="dot"></span>
        ${currentUser.admin ? 'Administrator' : 'Petugas Perpustakaan'}
    </div>

    <nav class="sidebar-nav">
        <span class="nav-label">Ruang Kerja</span>
        <a class="${active == 'dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/></svg>
            Dashboard
        </a>
        <a class="${active == 'buku' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/buku">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H19v18H6.5A2.5 2.5 0 0 1 4 18.5z"/><path d="M8 3v18"/></svg>
            Manajemen Buku
        </a>
        <a class="${active == 'kategori' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/kategori">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M20 13l-7 7-9-9V4h7z"/><circle cx="7.5" cy="7.5" r="1.2"/></svg>
            Kategori
        </a>
        <a class="${active == 'anggota' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/anggota">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><circle cx="9" cy="8" r="3.2"/><path d="M3 20c0-3.3 2.7-6 6-6s6 2.7 6 6"/><path d="M16 5.2a3 3 0 0 1 0 5.6M18 14.4c2 .8 3 2.4 3 5.6"/></svg>
            Anggota
        </a>

        <span class="nav-label">Transaksi</span>
        <a class="${active == 'peminjaman' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/peminjaman">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M4 6h11a3 3 0 0 1 3 3v9"/><path d="M7 6V4h11a3 3 0 0 1 3 3v9h-3"/><path d="M4 6v10a2 2 0 0 0 2 2h9"/></svg>
            Peminjaman
            <c:if test="${not empty menungguPeminjaman and menungguPeminjaman > 0}"><span class="count">${menungguPeminjaman}</span></c:if>
        </a>
        <a class="${active == 'pengembalian' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pengembalian">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M3 12a9 9 0 1 0 3-6.7"/><path d="M3 4v5h5"/></svg>
            Pengembalian
            <c:if test="${not empty menungguPengembalian and menungguPengembalian > 0}"><span class="count">${menungguPengembalian}</span></c:if>
        </a>
        <a class="${active == 'laporan' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/laporan">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M4 20V4M4 20h16"/><rect x="8" y="11" width="3" height="6"/><rect x="13" y="7" width="3" height="10"/><rect x="18" y="13" width="2" height="4"/></svg>
            Laporan
        </a>

        <c:if test="${currentUser.admin}">
            <span class="nav-label">Administrasi</span>
            <a class="${active == 'petugas' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/petugas">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><circle cx="12" cy="8" r="3.4"/><path d="M5 20c0-3.6 3.1-6.2 7-6.2s7 2.6 7 6.2"/></svg>
                Petugas
            </a>
            <a class="${active == 'administrator' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/administrator">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M12 3l7 3v6c0 4.4-3 8-7 9-4-1-7-4.6-7-9V6z"/><path d="M9.5 12l1.8 1.8 3.4-3.6"/></svg>
                Administrator
            </a>
            <a class="${active == 'pengaturan' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/pengaturan">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.7 1.7 0 0 0 .3 1.9l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.7 1.7 0 0 0-1.9-.3 1.7 1.7 0 0 0-1 1.5V21a2 2 0 1 1-4 0v-.1a1.7 1.7 0 0 0-1.1-1.5 1.7 1.7 0 0 0-1.9.3l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1a1.7 1.7 0 0 0 .3-1.9 1.7 1.7 0 0 0-1.5-1H3a2 2 0 1 1 0-4h.1a1.7 1.7 0 0 0 1.5-1.1 1.7 1.7 0 0 0-.3-1.9l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.7 1.7 0 0 0 1.9.3H9a1.7 1.7 0 0 0 1-1.5V3a2 2 0 1 1 4 0v.1a1.7 1.7 0 0 0 1 1.5 1.7 1.7 0 0 0 1.9-.3l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.7 1.7 0 0 0-.3 1.9V9a1.7 1.7 0 0 0 1.5 1H21a2 2 0 1 1 0 4h-.1a1.7 1.7 0 0 0-1.5 1z"/></svg>
                Pengaturan
            </a>
        </c:if>
    </nav>

    <div class="sidebar-foot">
        <div class="sidebar-user">
            <span class="avatar">${f:initials(currentUser.nama)}</span>
            <span class="who">
                <strong>${currentUser.nama}</strong>
                <span>ID ${currentUser.id} · ${currentUser.role}</span>
            </span>
        </div>
        <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/akun/password">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><circle cx="8" cy="15" r="4"/><path d="M10.8 12.2L20 3M17 6l2 2M14 9l2 2"/></svg>
            Ganti Password
        </a>
        <form method="post" action="${pageContext.request.contextPath}/logout" style="margin-top:.4rem">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <button class="btn btn-ghost btn-sm" type="submit">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"><path d="M15 4h4a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1h-4"/><path d="M10 8l-4 4 4 4M6 12h9"/></svg>
                Keluar
            </button>
        </form>
    </div>
</aside>
