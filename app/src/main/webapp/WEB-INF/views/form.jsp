<%@ include file="_header.jspf" %>
<main>
    <section class="entete-page">
        <div>
            <h1><c:out value="${empty etudiant.id ? 'Nouvel étudiant' : 'Modifier l’étudiant'}"/></h1>
            <p>Formulaire servi par le pod <strong>#<c:out value="${code}"/></strong>. L'enregistrement peut être traité par un autre pod.</p>
        </div>
    </section>

    <c:if test="${not empty erreurs}">
        <div class="alerte-ko" role="alert">
            <ul><c:forEach var="err" items="${erreurs}"><li><c:out value="${err}"/></li></c:forEach></ul>
        </div>
    </c:if>

    <form class="formulaire" method="post" action="${pageContext.request.contextPath}/etudiants">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="${etudiant.id}">

        <label>Nom
            <input type="text" name="nom" maxlength="100" required autocomplete="family-name" value="<c:out value='${etudiant.nom}'/>">
        </label>
        <label>Prénom
            <input type="text" name="prenom" maxlength="100" required autocomplete="given-name" value="<c:out value='${etudiant.prenom}'/>">
        </label>
        <label>Email
            <input type="email" name="email" maxlength="150" required autocomplete="email" value="<c:out value='${etudiant.email}'/>">
        </label>
        <label>Filière
            <input type="text" name="filiere" maxlength="100" placeholder="Génie informatique"
                   value="<c:out value='${etudiant.filiere}'/>">
        </label>

        <div class="boutons">
            <button type="submit" class="btn">Enregistrer</button>
            <a class="lien" href="${pageContext.request.contextPath}/etudiants">Annuler</a>
        </div>
    </form>
</main>
<%@ include file="_footer.jspf" %>
