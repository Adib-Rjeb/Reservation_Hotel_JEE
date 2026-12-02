<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Réservations - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
  <c:set var="activePage" value="reservations" scope="request"/>
  <jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>

  <main class="container">
    <div class="page-header">
      <div>
        <h1>Liste des réservations</h1>
        <p class="muted">Recherche, tri, pagination, annulation et export CSV</p>
      </div>
      <div class="header-actions">
        <c:url var="exportUrl" value="/export">
          <c:param name="keyword" value="${keyword}"/>
          <c:param name="statut" value="${statutFilter}"/>
          <c:param name="sortBy" value="${sortBy}"/>
          <c:param name="sortDir" value="${sortDir}"/>
        </c:url>
        <a class="btn btn-secondary" href="${exportUrl}">Exporter CSV</a>
        <a class="btn" href="${pageContext.request.contextPath}/reservations?action=new">+ Nouvelle réservation</a>
      </div>
    </div>

    <c:if test="${not empty successMessage}">
      <div class="alert alert-success"><c:out value="${successMessage}"/></div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}"/></div>
    </c:if>

    <section class="card">
      <form class="filter-bar" method="get" action="${pageContext.request.contextPath}/reservations">
        <div class="filter-grow">
          <label for="keyword">Mot-clé (client, CIN, n° chambre)</label>
          <input type="text" id="keyword" name="keyword" value="<c:out value='${keyword}'/>" placeholder="Nom, CIN ou numéro de chambre...">
        </div>
        <div>
          <label for="statut">Statut</label>
          <select id="statut" name="statut">
            <option value="">Tous</option>
            <option value="CONFIRMEE" ${statutFilter == 'CONFIRMEE' ? 'selected' : ''}>CONFIRMEE</option>
            <option value="EN_COURS" ${statutFilter == 'EN_COURS' ? 'selected' : ''}>EN_COURS</option>
            <option value="TERMINEE" ${statutFilter == 'TERMINEE' ? 'selected' : ''}>TERMINEE</option>
            <option value="ANNULEE" ${statutFilter == 'ANNULEE' ? 'selected' : ''}>ANNULEE</option>
          </select>
        </div>
        <button type="submit" class="btn">Filtrer</button>
        <c:if test="${not empty keyword || not empty statutFilter}">
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/reservations">Réinitialiser</a>
        </c:if>
      </form>

      <c:choose>
        <c:when test="${empty reservations}">
          <p class="empty-state">Aucune réservation ne correspond aux critères.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>
                    <c:url var="sortId" value="/reservations">
                      <c:param name="keyword" value="${keyword}"/><c:param name="statut" value="${statutFilter}"/>
                      <c:param name="sortBy" value="id"/>
                      <c:param name="sortDir" value="${sortBy == 'id' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortId}"># <c:if test="${sortBy == 'id'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>
                    <c:url var="sortClient" value="/reservations">
                      <c:param name="keyword" value="${keyword}"/><c:param name="statut" value="${statutFilter}"/>
                      <c:param name="sortBy" value="client"/>
                      <c:param name="sortDir" value="${sortBy == 'client' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortClient}">Client <c:if test="${sortBy == 'client'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>
                    <c:url var="sortChambre" value="/reservations">
                      <c:param name="keyword" value="${keyword}"/><c:param name="statut" value="${statutFilter}"/>
                      <c:param name="sortBy" value="chambre"/>
                      <c:param name="sortDir" value="${sortBy == 'chambre' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortChambre}">Chambre <c:if test="${sortBy == 'chambre'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>
                    <c:url var="sortArr" value="/reservations">
                      <c:param name="keyword" value="${keyword}"/><c:param name="statut" value="${statutFilter}"/>
                      <c:param name="sortBy" value="dateArrivee"/>
                      <c:param name="sortDir" value="${sortBy == 'dateArrivee' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortArr}">Arrivée <c:if test="${sortBy == 'dateArrivee'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>
                    <c:url var="sortDep" value="/reservations">
                      <c:param name="keyword" value="${keyword}"/><c:param name="statut" value="${statutFilter}"/>
                      <c:param name="sortBy" value="dateDepart"/>
                      <c:param name="sortDir" value="${sortBy == 'dateDepart' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortDep}">Départ <c:if test="${sortBy == 'dateDepart'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>Pers.</th>
                  <th>
                    <c:url var="sortMontant" value="/reservations">
                      <c:param name="keyword" value="${keyword}"/><c:param name="statut" value="${statutFilter}"/>
                      <c:param name="sortBy" value="montantTotal"/>
                      <c:param name="sortDir" value="${sortBy == 'montantTotal' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortMontant}">Montant <c:if test="${sortBy == 'montantTotal'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>
                    <c:url var="sortStatut" value="/reservations">
                      <c:param name="keyword" value="${keyword}"/><c:param name="statut" value="${statutFilter}"/>
                      <c:param name="sortBy" value="statut"/>
                      <c:param name="sortDir" value="${sortBy == 'statut' && sortDir == 'asc' ? 'desc' : 'asc'}"/>
                    </c:url>
                    <a href="${sortStatut}">Statut <c:if test="${sortBy == 'statut'}">${sortDir == 'asc' ? '▲' : '▼'}</c:if></a>
                  </th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="r" items="${reservations}">
                  <tr>
                    <td>#<c:out value="${r.id}"/></td>
                    <td>
                      <strong><c:out value="${r.client.nomComplet}"/></strong><br>
                      <span class="muted small"><c:out value="${r.client.cin}"/></span>
                    </td>
                    <td>Chambre <c:out value="${r.chambre.numero}"/><br><span class="muted small"><c:out value="${r.chambre.type}"/></span></td>
                    <td><c:out value="${r.dateArriveeFormatted}"/></td>
                    <td><c:out value="${r.dateDepartFormatted}"/></td>
                    <td><c:out value="${r.nbPersonnes}"/></td>
                    <td>
                      <fmt:formatNumber value="${r.montantTotal}" minFractionDigits="2" maxFractionDigits="2"/> DT<br>
                      <span class="muted small"><c:out value="${r.nombreNuits}"/> nuit(s)</span>
                    </td>
                    <td><span class="badge badge-${r.statut}"><c:out value="${r.statut}"/></span></td>
                    <td class="actions-cell">
                      <a class="btn btn-small btn-secondary"
                         href="${pageContext.request.contextPath}/reservations?action=edit&id=${r.id}">Modifier</a>
                      <c:if test="${r.annulable}">
                        <form class="inline-form" method="post" action="${pageContext.request.contextPath}/reservations"
                              onsubmit="return confirm('Confirmer l\'annulation de cette réservation ?');">
                          <input type="hidden" name="action" value="cancel">
                          <input type="hidden" name="id" value="${r.id}">
                          <button type="submit" class="btn btn-small btn-warning">Annuler</button>
                        </form>
                      </c:if>
                      <form class="inline-form" method="post" action="${pageContext.request.contextPath}/reservations"
                            onsubmit="return confirm('Confirmer la suppression définitive de cette réservation ?');">
                        <input type="hidden" name="action" value="delete">
                        <input type="hidden" name="id" value="${r.id}">
                        <button type="submit" class="btn btn-small btn-danger">Supprimer</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>

          <div class="pagination">
            <span class="muted small">
              Page <c:out value="${currentPage}"/> / <c:out value="${totalPages}"/> (<c:out value="${totalItems}"/> résultat(s))
            </span>
            <div class="pagination-links">
              <c:forEach begin="1" end="${totalPages}" var="p">
                <c:url var="pageUrl" value="/reservations">
                  <c:param name="keyword" value="${keyword}"/>
                  <c:param name="statut" value="${statutFilter}"/>
                  <c:param name="sortBy" value="${sortBy}"/>
                  <c:param name="sortDir" value="${sortDir}"/>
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
