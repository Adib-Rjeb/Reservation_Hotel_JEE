<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Clients - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="clients" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>Liste des clients</h1>
        <p class="muted">Recherche par nom, prénom ou CIN et gestion des fiches clients</p>
      </div>
      <a class="btn" href="${pageContext.request.contextPath}/clients?action=new">+ Nouveau client</a>
    </div>

    <c:if test="${not empty successMessage}">
      <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <section class="card">
      <form class="filter-bar" method="get" action="${pageContext.request.contextPath}/clients">
        <div class="filter-grow">
          <label for="keyword">Rechercher (nom, prénom, CIN)</label>
          <input type="text" id="keyword" name="keyword" value="<c:out value='${keyword}'/>" placeholder="Ex: Ben Ali, AB123456...">
        </div>
        <button type="submit" class="btn">Rechercher</button>
        <c:if test="${not empty keyword}">
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/clients">Réinitialiser</a>
        </c:if>
      </form>

      <c:choose>
        <c:when test="${empty clients}">
          <p class="empty-state">Aucun client trouvé.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>
                    <c:url var="sortNom" value="/clients">
                      <c:param name="keyword" value="${keyword}"/>
                      <c:param name="sortBy" value="nom"/>
                      <c:param name="sortDir" value="${sortBy == 'nom' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortNom}">Nom <c:if test="${sortBy == 'nom'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>
                    <c:url var="sortPrenom" value="/clients">
                      <c:param name="keyword" value="${keyword}"/>
                      <c:param name="sortBy" value="prenom"/>
                      <c:param name="sortDir" value="${sortBy == 'prenom' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortPrenom}">Prénom <c:if test="${sortBy == 'prenom'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>
                    <c:url var="sortCin" value="/clients">
                      <c:param name="keyword" value="${keyword}"/>
                      <c:param name="sortBy" value="cin"/>
                      <c:param name="sortDir" value="${sortBy == 'cin' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortCin}">CIN / Passeport <c:if test="${sortBy == 'cin'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>Téléphone</th>
                  <th>E-mail</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="cl" items="${clients}">
                  <tr>
                    <td><strong><c:out value="${cl.nom}"/></strong></td>
                    <td><c:out value="${cl.prenom}"/></td>
                    <td><code><c:out value="${cl.cin}"/></code></td>
                    <td><c:out value="${cl.telephone}"/></td>
                    <td><c:out value="${cl.email}"/></td>
                    <td class="actions-cell">
                      <a class="btn btn-small btn-secondary"
                         href="${pageContext.request.contextPath}/clients?action=edit&id=${cl.id}">Modifier</a>
                      <form class="inline-form" method="post" action="${pageContext.request.contextPath}/clients"
                            onsubmit="return confirm('Supprimer ce client ?');">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${cl.id}">
                        <button type="submit" class="btn btn-small btn-danger">Supprimer</button>
                      </form>
                    </td>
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
