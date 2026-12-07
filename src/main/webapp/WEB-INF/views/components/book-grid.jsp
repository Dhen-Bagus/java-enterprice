<div class="book-grid">
    <c:forEach var="b" items="${bukuList}">
        <a class="book-card" href="${pageContext.request.contextPath}${empty detailBase ? '/buku' : detailBase}?id=${b.idBuku}">
            <div class="book-cover cover-${b.idBuku % 5}">
                <span class="spine"></span>
                <span class="initials">${b.inisial}</span>
            </div>
            <div class="book-body">
                <span class="cat">${b.kategoriNama}</span>
                <h3>${b.judulBuku}</h3>
                <span class="author">${empty b.penulis ? 'Tanpa penulis' : b.penulis}</span>
                <div class="book-meta">
                    <span class="stock">
                        <c:choose>
                            <c:when test="${b.stokTersedia > 0}">Tersedia ${b.stokTersedia} dari ${b.stokTotal}</c:when>
                            <c:otherwise>Stok habis</c:otherwise>
                        </c:choose>
                    </span>
                    <span class="badge ${b.stokTersedia > 0 ? 'badge-success' : 'badge-neutral'}">
                        ${b.stokTersedia > 0 ? 'Tersedia' : 'Habis'}
                    </span>
                </div>
            </div>
        </a>
    </c:forEach>
</div>
<c:if test="${empty bukuList}">
    <div class="empty-state">
        <h3>Belum ada buku</h3>
        <p>Tidak ada koleksi yang cocok dengan pencarian Anda.</p>
    </div>
</c:if>
