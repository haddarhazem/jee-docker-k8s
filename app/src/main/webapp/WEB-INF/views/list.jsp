<%@ include file="_header.jspf" %>
<main>
    <section class="entete-page">
        <div>
            <h1>Étudiants</h1>
            <p><c:out value="${total}"/> étudiant(s) enregistré(s) dans PostgreSQL · liste lue par le pod
                <strong>#<c:out value="${code}"/></strong> sur <c:out value="${noeud}"/></p>
        </div>
        <a class="btn" href="${pageContext.request.contextPath}/etudiants?action=nouveau">Ajouter un étudiant</a>
    </section>

    <c:choose>
        <c:when test="${message == 'ajoute'}"><p class="alerte-ok" role="status">Étudiant ajouté.</p></c:when>
        <c:when test="${message == 'modifie'}"><p class="alerte-ok" role="status">Étudiant modifié.</p></c:when>
        <c:when test="${message == 'supprime'}"><p class="alerte-ok" role="status">Étudiant supprimé.</p></c:when>
    </c:choose>

    <c:choose>
        <c:when test="${empty etudiants}">
            <p class="vide">Aucun étudiant pour le moment. Ajoutez-en un : il sera enregistré sur le volume persistant de PostgreSQL.</p>
        </c:when>
        <c:otherwise>
            <table class="liste">
                <thead>
                <tr><th scope="col">N°</th><th scope="col">Nom</th><th scope="col">Prénom</th><th scope="col">Email</th><th scope="col">Filière</th><th scope="col"><span class="sr-only">Actions</span></th></tr>
                </thead>
                <tbody>
                <c:forEach var="e" items="${etudiants}">
                    <tr>
                        <td class="num"><c:out value="${e.id}"/></td>
                        <td><c:out value="${e.nom}"/></td>
                        <td><c:out value="${e.prenom}"/></td>
                        <td><c:out value="${e.email}"/></td>
                        <td><c:out value="${e.filiere}"/></td>
                        <td>
                            <div class="actions-ligne">
                                <a class="lien" href="${pageContext.request.contextPath}/etudiants?action=modifier&amp;id=${e.id}">Modifier</a>
                                <form method="post" action="${pageContext.request.contextPath}/etudiants"
                                      onsubmit="return confirm('Supprimer cet étudiant ?');">
                                    <input type="hidden" name="action" value="supprimer">
                                    <input type="hidden" name="id" value="${e.id}">
                                    <button type="submit" class="lien-danger">Supprimer</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
<%@ include file="_footer.jspf" %>
