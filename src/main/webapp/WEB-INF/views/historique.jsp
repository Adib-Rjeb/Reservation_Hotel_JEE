<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Historique des opérations - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="historique" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>Journal des opérations</h1>
        <p class="muted">Traçabilité des actions effectuées par les utilisateurs (O6)</p>
      </div>
    </div>

    <section class="card">
      <form class="filter-bar" method="get" action="${pageContext.request.contextPath}/historique">
        <div>
          <label for="actionFilter">Filtrer par type d'action</label>
          <select id="actionFilter" name="actionFilter">
            <option value="">Toutes les actions</option>
            <option value="CONNEXION" ${actionFilter == 'CONNEXION' ? 'selected' : ''}>CONNEXION</option>
            <option value="DECONNEXION" ${actionFilter == 'DECONNEXION' ? 'selected' : ''}>DECONNEXION</option>
            <option value="CREATION" ${actionFilter == 'CREATION' ? 'selected' : ''}>CREATION</option>
            <option value="MODIFICATION" ${actionFilter == 'MODIFICATION' ? 'selected' : ''}>MODIFICATION</option>
            <option value="ANNULATION" ${actionFilter == 'ANNULATION' ? 'selected' : ''}>ANNULATION</option>
            <option value="SUPPRESSION" ${actionFilter == 'SUPPRESSION' ? 'selected' : ''}>SUPPRESSION</option>
            <option value="EXPORT_CSV" ${actionFilter == 'EXPORT_CSV' ? 'selected' : ''}>EXPORT_CSV</option>
          </select>
        </div>
        <button type="submit" class="btn">Filtrer</button>
        <c:if test="${not empty actionFilter}">
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/historique">Réinitialiser</a>
        </c:if>
      </form>

      <c:choose>
        <c:when test="${empty historiques}">
          <p class="empty-state">Aucune opération enregistrée.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Date et heure</th>
                  <th>Utilisateur</th>
                  <th>Action</th>
                  <th>Entité / Détail</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="h" items="${historiques}">
                  <tr>
                    <td><c:out value="${h.dateActionFormatted}"/></td>
                    <td>
                      <strong><c:out value="${h.utilisateur.nom}"/></strong>
                      (<span class="muted"><c:out value="${h.utilisateur.login}"/></span>)
                    </td>
                    <td><span class="badge badge-${h.action}"><c:out value="${h.action}"/></span></td>
                    <td><c:out value="${h.entite}"/></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>

          <div class="pagination">
            <span class="muted small">
              Page <c:out value="${currentPage}"/> / <c:out value="${totalPages}"/> (<c:out value="${totalItems}"/> entrée(s))
            </span>
            <div class="pagination-links">
              <c:forEach begin="1" end="${totalPages}" var="p">
                <c:url var="pageUrl" value="/historique">
                  <c:param name="actionFilter" value="${actionFilter}"/>
                  <c:param name="page" value="${p}"/>
                </c:url>
                <a class="page-link ${p == currentPage ? 'active' : ''}" href="${pageUrl}"><c:out value="${p}"/></a>
              </c:forEach>
            </div>
          </div>
        </c:otherwise>
      </c:choose>
    </section>
  </main>
</body>
</html>
