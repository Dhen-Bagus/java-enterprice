<header class="topbar">
    <button class="btn btn-ghost btn-icon burger" type="button" data-sidebar-toggle aria-label="Buka menu">
        <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
    </button>
    <span class="topbar-title">${empty pageTitle ? 'Dashboard' : pageTitle}</span>

    <form class="topbar-search" method="get" action="${pageContext.request.contextPath}/admin/buku" role="search">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg>
        <input class="input" type="search" name="q" placeholder="Cari judul, penulis, atau kode…" value="${q}" aria-label="Cari buku">
    </form>

    <div class="topbar-user">
        <span class="avatar">${f:initials(currentUser.nama)}</span>
        <span class="small" style="line-height:1.2">
            <strong style="display:block">${currentUser.nama}</strong>
            <span class="muted">${currentUser.admin ? 'Administrator' : 'Petugas'}</span>
        </span>
    </div>
</header>
