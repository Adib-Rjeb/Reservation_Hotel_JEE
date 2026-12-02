<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="topbar">
  <div class="topbar-inner">
    <a class="brand" href="${pageContext.request.contextPath}/dashboard">Hôtel Manager</a>
    <nav class="nav-links">
      <a class="${activePage == 'dashboard' ? 'active' : ''}"
         href="${pageContext.request.contextPath}/dashboard">Tableau de bord</a>
      <a class="${activePage == 'chambres' ? 'active' : ''}"
         href="${pageContext.request.contextPath}/chambres">Chambres</a>
      <a class="${activePage == 'clients' ? 'active' : ''}"
         href="${pageContext.request.contextPath}/clients">Clients</a>
      <a class="${activePage == 'reservations' ? 'active' : ''}"
         href="${pageContext.request.contextPath}/reservations">Réservations</a>
      <c:if test="${sessionScope.user.admin}">
        <a class="${activePage == 'utilisateurs' ? 'active' : ''}"
           href="${pageContext.request.contextPath}/utilisateurs">Utilisateurs</a>
        <a class="${activePage == 'historique' ? 'active' : ''}"
           href="${pageContext.request.contextPath}/historique">Historique</a>
      </c:if>
    </nav>
    <div class="user-bar">
      <span class="user-name"><c:out value="${sessionScope.user.nom}"/></span>
      <span class="badge badge-role"><c:out value="${sessionScope.user.role}"/></span>
      <a href="${pageContext.request.contextPath}/logout" class="btn btn-small btn-outline-light">Déconnexion</a>
    </div>
  </div>
</header>
