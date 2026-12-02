<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Erreur - Hôtel Manager</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="login-page">
  <main class="login-card error-card">
    <c:set var="statusCode" value="${requestScope['jakarta.servlet.error.status_code']}"/>
    <span class="error-code">
      <c:choose>
        <c:when test="${not empty statusCode}"><c:out value="${statusCode}"/></c:when>
        <c:otherwise>Erreur</c:otherwise>
      </c:choose>
    </span>
    <h1>
      <c:choose>
        <c:when test="${statusCode == 403}">Accès refusé</c:when>
        <c:when test="${statusCode == 404}">Page introuvable</c:when>
        <c:otherwise>Oups, une erreur est survenue</c:otherwise>
      </c:choose>
    </h1>
    <p class="muted">
      <c:choose>
        <c:when test="${statusCode == 403}">
          Vous n'avez pas les droits nécessaires pour accéder à cette ressource.
        </c:when>
        <c:when test="${statusCode == 404}">
          La page demandée n'existe pas ou a été déplacée.
        </c:when>
        <c:otherwise>
          Une erreur inattendue s'est produite lors du traitement de votre demande. Veuillez réessayer.
        </c:otherwise>
      </c:choose>
    </p>
    <a class="btn" href="${pageContext.request.contextPath}/dashboard">Retour au tableau de bord</a>
  </main>
</body>
</html>
