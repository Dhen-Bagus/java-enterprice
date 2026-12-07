<c:if test="${not empty sessionScope.flash}">
    <div class="alert alert-${sessionScope.flash.type}" data-auto-dismiss role="alert">
        <span>${sessionScope.flash.message}</span>
        <button type="button" class="alert-close" aria-label="Tutup">&times;</button>
    </div>
    <c:remove var="flash" scope="session"/>
</c:if>
<c:if test="${not empty error}">
    <div class="alert alert-danger" role="alert">
        <span>${error}</span>
        <button type="button" class="alert-close" aria-label="Tutup">&times;</button>
    </div>
</c:if>
