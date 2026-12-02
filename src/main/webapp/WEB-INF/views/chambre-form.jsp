<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${chambre.id == 0 ? 'Nouvelle chambre' : 'Modifier chambre'} - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="chambres" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>${chambre.id == 0 ? 'Ajouter une chambre' : 'Modifier une chambre'}</h1>
        <p class="muted">Renseignez les caractéristiques de la chambre</p>
      </div>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/chambres">Retour à la liste</a>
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

      <form method="post" action="${pageContext.request.contextPath}/chambres">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${chambre.id}">

        <div class="form-grid">
          <div>
            <label for="numero">Numéro *</label>
            <input type="text" id="numero" name="numero" value="<c:out value='${chambre.numero}'/>" required maxlength="20" placeholder="Ex: 101">
          </div>

          <div>
            <label for="type">Type *</label>
            <select id="type" name="type" required>
              <option value="SIMPLE" ${chambre.type == 'SIMPLE' ? 'selected' : ''}>SIMPLE</option>
              <option value="DOUBLE" ${chambre.type == 'DOUBLE' ? 'selected' : ''}>DOUBLE</option>
              <option value="SUITE" ${chambre.type == 'SUITE' ? 'selected' : ''}>SUITE</option>
            </select>
          </div>

          <div>
            <label for="capacite">Capacité (personnes) *</label>
            <input type="number" id="capacite" name="capacite" value="${chambre.capacite > 0 ? chambre.capacite : 1}" min="1" max="20" required>
          </div>

          <div>
            <label for="prixParNuit">Prix par nuit (DT) *</label>
            <input type="number" id="prixParNuit" name="prixParNuit" step="0.01" min="1"
                   value="<c:out value='${chambre.prixParNuit}'/>" required placeholder="Ex: 120.00">
          </div>

          <div>
            <label for="etage">Étage *</label>
            <input type="number" id="etage" name="etage" value="${chambre.etage}" min="0" max="100" required>
          </div>

          <div>
            <label for="statut">Statut *</label>
            <select id="statut" name="statut" required>
              <option value="DISPONIBLE" ${chambre.statut == 'DISPONIBLE' || empty chambre.statut ? 'selected' : ''}>DISPONIBLE</option>
              <option value="MAINTENANCE" ${chambre.statut == 'MAINTENANCE' ? 'selected' : ''}>MAINTENANCE</option>
            </select>
          </div>
        </div>

        <label for="photo">Photo (chemin relatif ou URL, optionnel)</label>
        <input type="text" id="photo" name="photo" value="<c:out value='${chambre.photo}'/>"
               placeholder="Laisser vide pour l'image par défaut (/images/chambre-simple.svg)">

        <div class="form-actions">
          <button type="submit" class="btn">Enregistrer</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/chambres">Annuler</a>
        </div>
      </form>
    </section>
  </main>
</body>
</html>
