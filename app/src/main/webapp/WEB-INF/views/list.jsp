<%@ include file="_header.jspf" %>

<section class="entete-page">
    <div>
        <h1>Étudiants</h1>
        <p class="compteur"><c:out value="${total}"/> étudiant(s) enregistré(s) dans PostgreSQL</p>
    </div>
    <a class="bouton" href="${pageContext.request.contextPath}/etudiants?action=nouveau">+ Ajouter un étudiant</a>
</section>

<c:choose>
    <c:when test="${message == 'ajoute'}"><p class="alerte succes">Étudiant ajouté.</p></c:when>
    <c:when test="${message == 'modifie'}"><p class="alerte succes">Étudiant modifié.</p></c:when>
    <c:when test="${message == 'supprime'}"><p class="alerte succes">Étudiant supprimé.</p></c:when>
</c:choose>

<c:choose>
    <c:when test="${empty etudiants}">
        <p class="vide">Aucun étudiant pour le moment.</p>
    </c:when>
    <c:otherwise>
        <table>
            <thead>
            <tr><th>#</th><th>Nom</th><th>Prénom</th><th>Email</th><th>Filière</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="e" items="${etudiants}">
                <tr>
                    <td class="num"><c:out value="${e.id}"/></td>
                    <td><c:out value="${e.nom}"/></td>
                    <td><c:out value="${e.prenom}"/></td>
                    <td><c:out value="${e.email}"/></td>
                    <td><c:out value="${e.filiere}"/></td>
                    <td class="actions">
                        <a href="${pageContext.request.contextPath}/etudiants?action=modifier&amp;id=${e.id}">Modifier</a>
                        <form method="post" action="${pageContext.request.contextPath}/etudiants"
                              onsubmit="return confirm('Supprimer cet étudiant ?');">
                            <input type="hidden" name="action" value="supprimer">
                            <input type="hidden" name="id" value="${e.id}">
                            <button type="submit" class="lien-danger">Supprimer</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<%@ include file="_footer.jspf" %>
