<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Connexion - Hôtel</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="login-page">
  <main class="login-card">
    <h1>Hôtel Manager</h1>
    <p class="muted">Connectez-vous pour accéder à l'application</p>

    <c:if test="${not empty erreur}">
      <div class="alert alert-error"><c:out value="${erreur}"/></div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
      <label for="login">Login</label>
      <input type="text" id="login" name="login" value="<c:out value='${lastLogin}'/>" required autofocus>

      <label for="motDePasse">Mot de passe</label>
      <input type="password" id="motDePasse" name="motDePasse" required>

      <button type="submit" class="btn">Se connecter</button>
    </form>

    <c:if test="${not empty lastLogin}">
      <p class="muted small">Dernier login utilisé : <strong><c:out value="${lastLogin}"/></strong></p>
    </c:if>
  </main>
</body>
</html>
