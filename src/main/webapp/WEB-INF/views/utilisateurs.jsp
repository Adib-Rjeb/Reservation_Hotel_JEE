<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Utilisateurs - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="utilisateurs" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>Gestion des utilisateurs</h1>
        <p class="muted">Comptes d'accès et rôles (ADMIN / RECEPTIONNISTE)</p>
      </div>
      <a class="btn" href="${pageContext.request.contextPath}/utilisateurs?action=new">+ Nouvel utilisateur</a>
    </div>

    <c:if test="${not empty successMessage}">
      <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <section class="card">
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>#</th>
              <th>Nom</th>
              <th>Login</th>
              <th>Rôle</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="u" items="${utilisateurs}">
              <tr>
                <td>#<c:out value="${u.id}"/></td>
                <td><strong><c:out value="${u.nom}"/></strong></td>
                <td><code><c:out value="${u.login}"/></code></td>
                <td><span class="badge badge-${u.role}"><c:out value="${u.role}"/></span></td>
                <td class="actions-cell">
                  <a class="btn btn-small btn-secondary"
                     href="${pageContext.request.contextPath}/utilisateurs?action=edit&id=${u.id}">Modifier</a>
                  <c:if test="${u.id != sessionScope.user.id}">
                    <form class="inline-form" method="post" action="${pageContext.request.contextPath}/utilisateurs"
                          onsubmit="return confirm('Confirmer la suppression de cet utilisateur ?');">
                      <input type="hidden" name="action" value="delete">
                      <input type="hidden" name="id" value="${u.id}">
                      <button type="submit" class="btn btn-small btn-danger">Supprimer</button>
                    </form>
                  </c:if>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </section>
  </main>
</body>
</html>
