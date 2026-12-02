<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${utilisateurForm.id == 0 ? 'Nouvel utilisateur' : 'Modifier utilisateur'} - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="utilisateurs" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>${utilisateurForm.id == 0 ? 'Nouvel utilisateur' : 'Modifier l\'utilisateur'}</h1>
        <p class="muted">Les mots de passe sont stockés sous forme hachée (PBKDF2)</p>
      </div>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/utilisateurs">Retour à la liste</a>
    </div>

    <section class="card form-card">
      <c:if test="${not empty erreurs}">
        <div class="alert alert-error">
          <strong>Veuillez corriger les erreurs suivantes :</strong>
          <ul>
            <c:forEach var="err" items="${erreurs}">
              <li><c:out value="${err}"/></li>
            </c:forEach>
          </ul>
        </div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/utilisateurs">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${utilisateurForm.id}">

        <div class="form-grid">
          <div>
            <label for="nom">Nom complet *</label>
            <input type="text" id="nom" name="nom" value="<c:out value='${utilisateurForm.nom}'/>" required maxlength="100">
          </div>

          <div>
            <label for="login">Login *</label>
            <input type="text" id="login" name="login" value="<c:out value='${utilisateurForm.login}'/>" required maxlength="50">
          </div>

          <div>
            <label for="role">Rôle *</label>
            <select id="role" name="role" required>
              <option value="RECEPTIONNISTE" ${utilisateurForm.role == 'RECEPTIONNISTE' ? 'selected' : ''}>RECEPTIONNISTE</option>
              <option value="ADMIN" ${utilisateurForm.role == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
            </select>
          </div>

          <div>
            <label for="motDePasse">
              Mot de passe ${utilisateurForm.id == 0 ? '*' : '(laisser vide pour conserver l\'actuel)'}
            </label>
            <input type="password" id="motDePasse" name="motDePasse"
                   ${utilisateurForm.id == 0 ? 'required' : ''} minlength="6" autocomplete="new-password">
          </div>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn">Enregistrer</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/utilisateurs">Annuler</a>
        </div>
      </form>
    </section>
  </main>
</body>
</html>
