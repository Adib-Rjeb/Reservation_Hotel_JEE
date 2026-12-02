<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Tableau de bord - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="dashboard" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>Tableau de bord</h1>
        <p class="muted">Bienvenue, <c:out value="${sessionScope.user.nom}"/> — Vue synthétique de l'activité de l'hôtel</p>
      </div>
      <div class="header-actions">
        <a class="btn" href="${pageContext.request.contextPath}/reservations?action=new">+ Nouvelle réservation</a>
      </div>
    </div>

    <section class="stats-grid">
      <article class="stat-card">
        <span class="stat-label">Nombre de chambres</span>
        <strong class="stat-value"><c:out value="${totalChambres}"/></strong>
        <span class="stat-sub"><c:out value="${chambresMaintenance}"/> en maintenance</span>
      </article>

      <article class="stat-card stat-success">
        <span class="stat-label">Chambres disponibles</span>
        <strong class="stat-value"><c:out value="${chambresDisponibles}"/></strong>
        <span class="stat-sub"><c:out value="${chambresOccupees}"/> occupée(s) aujourd'hui</span>
      </article>

      <article class="stat-card stat-info">
        <span class="stat-label">Taux d'occupation</span>
        <strong class="stat-value"><c:out value="${tauxOccupation}"/> %</strong>
        <div class="progress-track">
          <div class="progress-fill" style="width: ${tauxOccupation}%;"></div>
        </div>
      </article>

      <article class="stat-card stat-warning">
        <span class="stat-label">Réservations en cours</span>
        <strong class="stat-value"><c:out value="${reservationsEnCours}"/></strong>
        <span class="stat-sub"><c:out value="${reservationsConfirmees}"/> confirmée(s) à venir</span>
      </article>

      <article class="stat-card stat-accent">
        <span class="stat-label">Revenu estimé</span>
        <strong class="stat-value">
          <fmt:formatNumber value="${revenuEstime}" minFractionDigits="2" maxFractionDigits="2"/> DT
        </strong>
        <span class="stat-sub"><c:out value="${totalClients}"/> client(s) enregistré(s)</span>
      </article>
    </section>

    <section class="card">
      <div class="card-header">
        <h2>Dernières réservations</h2>
        <a class="btn btn-small btn-secondary" href="${pageContext.request.contextPath}/reservations">Voir toutes</a>
      </div>

      <c:choose>
        <c:when test="${empty dernieresReservations}">
          <p class="empty-state">Aucune réservation enregistrée pour le moment.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <th>Client</th>
                  <th>Chambre</th>
                  <th>Arrivée</th>
                  <th>Départ</th>
                  <th>Montant</th>
                  <th>Statut</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="r" items="${dernieresReservations}">
                  <tr>
                    <td>#<c:out value="${r.id}"/></td>
                    <td><c:out value="${r.client.nomComplet}"/></td>
                    <td>Chambre <c:out value="${r.chambre.numero}"/> (<c:out value="${r.chambre.type}"/>)</td>
                    <td><c:out value="${r.dateArriveeFormatted}"/></td>
                    <td><c:out value="${r.dateDepartFormatted}"/></td>
                    <td><fmt:formatNumber value="${r.montantTotal}" minFractionDigits="2" maxFractionDigits="2"/> DT</td>
                    <td><span class="badge badge-${r.statut}"><c:out value="${r.statut}"/></span></td>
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
