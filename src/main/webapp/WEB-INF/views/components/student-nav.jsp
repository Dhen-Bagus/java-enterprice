<header class="top-nav">
    <div class="container">
        <a class="brand" href="${pageContext.request.contextPath}/mahasiswa/dashboard">
            <span class="brand-mark">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6">
                    <path d="M4 5.5A2.5 2.5 0 0 1 6.5 3H19v18H6.5A2.5 2.5 0 0 1 4 18.5z"/>
                    <path d="M8 3v18M12 7h4M12 11h4"/>
                </svg>
            </span>
            <span class="brand-text"><strong>Pustaka</strong><span>Kampus</span></span>
        </a>

        <nav class="nav-links" id="navLinks">
            <a href="${pageContext.request.contextPath}/mahasiswa/dashboard">Dashboard</a>
            <a href="${pageContext.request.contextPath}/mahasiswa/katalog">Katalog</a>
            <a href="${pageContext.request.contextPath}/mahasiswa/peminjaman">Peminjaman</a>
            <a href="${pageContext.request.contextPath}/mahasiswa/pengembalian">Pengembalian</a>
            <a href="${pageContext.request.contextPath}/mahasiswa/profil">Profil</a>
        </nav>

        <div class="nav-actions">
            <a class="btn btn-ghost btn-sm" href="${pageContext.request.contextPath}/mahasiswa/profil">
                <span class="avatar" style="width:30px;height:30px;font-size:.7rem">${f:initials(currentUser.nama)}</span>
                <span class="small">${currentUser.nim}</span>
            </a>
            <form method="post" action="${pageContext.request.contextPath}/logout">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <button class="btn btn-outline btn-sm" type="submit">Keluar</button>
            </form>
            <button class="btn btn-ghost btn-icon nav-toggle" type="button" data-nav-toggle aria-label="Menu">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
            </button>
        </div>
    </div>
</header>
