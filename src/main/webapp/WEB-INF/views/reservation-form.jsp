<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>${reservation.id == 0 ? 'Nouvelle réservation' : 'Modifier réservation'} - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="reservations" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>${reservation.id == 0 ? 'Nouvelle réservation' : 'Modifier la réservation'}</h1>
        <p class="muted">Associer un client et une chambre selon les règles de disponibilité</p>
      </div>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/reservations">Retour à la liste</a>
    </div>

    <section class="card form-card">
      <c:if test="${not empty erreurs}">
        <div class="alert alert-error">
          <strong>Impossible d'enregistrer la réservation :</strong>
          <ul>
            <c:forEach var="err" items="${erreurs}">
              <li><c:out value="${err}"/></li>
            </c:forEach>
          </ul>
        </div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/reservations">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${reservation.id}">

        <div class="form-grid">
          <div>
            <label for="clientId">Client *</label>
            <select id="clientId" name="clientId" required>
              <option value="">-- Sélectionner un client --</option>
              <c:forEach var="cl" items="${clients}">
                <option value="${cl.id}" ${reservation.client != null && reservation.client.id == cl.id ? 'selected' : ''}>
                  <c:out value="${cl.nomComplet}"/> (<c:out value="${cl.cin}"/>)
                </option>
              </c:forEach>
            </select>
          </div>

          <div>
            <label for="chambreId">Chambre *</label>
            <select id="chambreId" name="chambreId" required>
              <option value="" data-prix="0" data-cap="1">-- Sélectionner une chambre --</option>
              <c:forEach var="ch" items="${chambres}">
                <option value="${ch.id}"
                        data-prix="${ch.prixParNuit}"
                        data-cap="${ch.capacite}"
                        ${reservation.chambre != null && reservation.chambre.id == ch.id ? 'selected' : ''}>
                  Chambre <c:out value="${ch.numero}"/> — <c:out value="${ch.type}"/> (max <c:out value="${ch.capacite}"/> pers., <c:out value="${ch.prixParNuit}"/> DT/nuit)
                  <c:if test="${ch.maintenance}"> [MAINTENANCE]</c:if>
                </option>
              </c:forEach>
            </select>
          </div>

          <div>
            <label for="dateArrivee">Date d'arrivée *</label>
            <input type="date" id="dateArrivee" name="dateArrivee" value="${reservation.dateArriveeIso}" required>
          </div>

          <div>
            <label for="dateDepart">Date de départ *</label>
            <input type="date" id="dateDepart" name="dateDepart" value="${reservation.dateDepartIso}" required>
          </div>

          <div>
            <label for="nbPersonnes">Nombre de personnes *</label>
            <input type="number" id="nbPersonnes" name="nbPersonnes"
                   value="${reservation.nbPersonnes > 0 ? reservation.nbPersonnes : 1}" min="1" max="20" required>
          </div>

          <div>
            <label for="statut">Statut *</label>
            <select id="statut" name="statut" required>
              <option value="CONFIRMEE" ${reservation.statut == 'CONFIRMEE' || empty reservation.statut ? 'selected' : ''}>CONFIRMEE</option>
              <c:if test="${reservation.id > 0}">
                <option value="EN_COURS" ${reservation.statut == 'EN_COURS' ? 'selected' : ''}>EN_COURS</option>
                <option value="TERMINEE" ${reservation.statut == 'TERMINEE' ? 'selected' : ''}>TERMINEE</option>
                <option value="ANNULEE" ${reservation.statut == 'ANNULEE' ? 'selected' : ''}>ANNULEE</option>
              </c:if>
            </select>
          </div>
        </div>

        <div class="estimate-box" id="montantPreview">
          Montant estimé : <span id="montantValue">0.00 DT</span>
          <span class="small muted" id="nuitsDetail"></span>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn">Enregistrer la réservation</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/reservations">Annuler</a>
        </div>
      </form>
    </section>
  </main>

  <script>
    (function () {
      var chambreEl = document.getElementById('chambreId');
      var arriveeEl = document.getElementById('dateArrivee');
      var departEl = document.getElementById('dateDepart');
      var montantEl = document.getElementById('montantValue');
      var detailEl = document.getElementById('nuitsDetail');

      function updateEstimate() {
        var opt = chambreEl.options[chambreEl.selectedIndex];
        var prix = parseFloat(opt ? opt.getAttribute('data-prix') : '0') || 0;
        var d1 = arriveeEl.value ? new Date(arriveeEl.value) : null;
        var d2 = departEl.value ? new Date(departEl.value) : null;
        if (d1 && d2 && d2 > d1 && prix > 0) {
          var nuits = Math.round((d2 - d1) / (1000 * 60 * 60 * 24));
          var total = (nuits * prix).toFixed(2);
          montantEl.textContent = total + ' DT';
          detailEl.textContent = '(' + nuits + ' nuit(s) × ' + prix.toFixed(2) + ' DT)';
        } else {
          montantEl.textContent = '0.00 DT';
          detailEl.textContent = '';
        }
      }

      chambreEl.addEventListener('change', updateEstimate);
      arriveeEl.addEventListener('change', updateEstimate);
      departEl.addEventListener('change', updateEstimate);
      updateEstimate();
    })();
  </script>
</body>
</html>
