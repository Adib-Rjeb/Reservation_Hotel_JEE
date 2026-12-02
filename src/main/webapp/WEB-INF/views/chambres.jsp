<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Chambres - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="chambres" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>Liste des chambres</h1>
        <p class="muted">Catalogue, tarifs par nuit et disponibilité des chambres</p>
      </div>
      <c:if test="${sessionScope.user.admin}">
        <a class="btn" href="${pageContext.request.contextPath}/chambres?action=new">+ Ajouter une chambre</a>
      </c:if>
    </div>

    <c:if test="${not empty successMessage}">
      <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <section class="card">
      <c:choose>
        <c:when test="${empty chambres}">
          <p class="empty-state">Aucune chambre enregistrée.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Photo</th>
                  <th>
                    <a href="${pageContext.request.contextPath}/chambres?sortBy=numero&sortDir=${sortBy == 'numero' && sortDir == 'asc' ? 'desc' : 'asc'}">
                      Numéro <c:if test="${sortBy == 'numero'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if>
                    </a>
                  </th>
                  <th>
                    <a href="${pageContext.request.contextPath}/chambres?sortBy=type&sortDir=${sortBy == 'type' && sortDir == 'asc' ? 'desc' : 'asc'}">
                      Type <c:if test="${sortBy == 'type'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if>
                    </a>
                  </th>
                  <th>
                    <a href="${pageContext.request.contextPath}/chambres?sortBy=capacite&sortDir=${sortBy == 'capacite' && sortDir == 'asc' ? 'desc' : 'asc'}">
                      Capacité <c:if test="${sortBy == 'capacite'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if>
                    </a>
                  </th>
                  <th>
                    <a href="${pageContext.request.contextPath}/chambres?sortBy=prixParNuit&sortDir=${sortBy == 'prixParNuit' && sortDir == 'asc' ? 'desc' : 'asc'}">
                      Prix / nuit <c:if test="${sortBy == 'prixParNuit'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if>
                    </a>
                  </th>
                  <th>
                    <a href="${pageContext.request.contextPath}/chambres?sortBy=etage&sortDir=${sortBy == 'etage' && sortDir == 'asc' ? 'desc' : 'asc'}">
                      Étage <c:if test="${sortBy == 'etage'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if>
                    </a>
                  </th>
                  <th>
                    <a href="${pageContext.request.contextPath}/chambres?sortBy=statut&sortDir=${sortBy == 'statut' && sortDir == 'asc' ? 'desc' : 'asc'}">
                      Statut <c:if test="${sortBy == 'statut'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if>
                    </a>
                  </th>
                  <c:if test="${sessionScope.user.admin}">
                    <th>Actions</th>
                  </c:if>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="c" items="${chambres}">
                  <tr>
                    <td>
                      <c:choose>
                        <c:when test="${not empty c.photo && c.photo.startsWith('/')}">
                          <img class="room-thumb" src="${pageContext.request.contextPath}${c.photo}" alt="Chambre <c:out value='${c.numero}'/>">
                        </c:when>
                        <c:when test="${not empty c.photo}">
                          <img class="room-thumb" src="<c:out value='${c.photo}'/>" alt="Chambre <c:out value='${c.numero}'/>">
                        </c:when>
                        <c:otherwise>
                          <img class="room-thumb" src="${pageContext.request.contextPath}/images/chambre-simple.svg" alt="Chambre">
                        </c:otherwise>
                      </c:choose>
                    </td>
                    <td><strong><c:out value="${c.numero}"/></strong></td>
                    <td><c:out value="${c.type}"/></td>
                    <td><c:out value="${c.capacite}"/> pers.</td>
                    <td><fmt:formatNumber value="${c.prixParNuit}" minFractionDigits="2" maxFractionDigits="2"/> DT</td>
                    <td>Étage <c:out value="${c.etage}"/></td>
                    <td><span class="badge badge-${c.statut}"><c:out value="${c.statut}"/></span></td>
                    <c:if test="${sessionScope.user.admin}">
                      <td class="actions-cell">
                        <a class="btn btn-small btn-secondary"
                           href="${pageContext.request.contextPath}/chambres?action=edit&id=${c.id}">Modifier</a>
                        <form class="inline-form" method="post" action="${pageContext.request.contextPath}/chambres"
                              onsubmit="return confirm('Confirmer la suppression de cette chambre ?');">
                          <input type="hidden" name="action" value="delete">
                          <input type="hidden" name="id" value="${c.id}">
                          <button type="submit" class="btn btn-small btn-danger">Supprimer</button>
                        </form>
                      </td>
                    </c:if>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
    </section>
  </main>
</body>
</html>
