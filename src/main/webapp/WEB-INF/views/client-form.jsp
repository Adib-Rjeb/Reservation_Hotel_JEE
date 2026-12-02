<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${client.id == 0 ? 'Nouveau client' : 'Modifier client'} - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="clients" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>${client.id == 0 ? 'Nouveau client' : 'Modifier le client'}</h1>
        <p class="muted">Coordonnées et identifiant CIN / passeport unique</p>
      </div>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/clients">Retour à la liste</a>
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

      <form method="post" action="${pageContext.request.contextPath}/clients">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${client.id}">

        <div class="form-grid">
          <div>
            <label for="nom">Nom *</label>
            <input type="text" id="nom" name="nom" value="<c:out value='${client.nom}'/>" required maxlength="80">
          </div>

          <div>
            <label for="prenom">Prénom *</label>
            <input type="text" id="prenom" name="prenom" value="<c:out value='${client.prenom}'/>" required maxlength="80">
          </div>

          <div>
            <label for="cin">CIN / Passeport *</label>
            <input type="text" id="cin" name="cin" value="<c:out value='${client.cin}'/>" required maxlength="30" placeholder="Ex: AB123456">
          </div>

          <div>
            <label for="telephone">Téléphone *</label>
            <input type="text" id="telephone" name="telephone" value="<c:out value='${client.telephone}'/>" required maxlength="30" placeholder="Ex: +216 20 123 456">
          </div>
        </div>

        <label for="email">Adresse e-mail *</label>
        <input type="email" id="email" name="email" value="<c:out value='${client.email}'/>" required maxlength="120" placeholder="client@exemple.tn">

        <div class="form-actions">
          <button type="submit" class="btn">Enregistrer</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/clients">Annuler</a>
        </div>
      </form>
    </section>
  </main>
</body>
</html>
