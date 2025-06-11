function toggleMenu() {
    const sideMenu = document.getElementById('sideMenu');
    const menuMask = document.getElementById('menu-mask');
    const bars = document.querySelectorAll('.menu-toggle .bar');

    sideMenu.classList.toggle('active');
    menuMask.style.display = sideMenu.classList.contains('active') ? 'block' : 'none';
    bars.forEach(bar => bar.classList.toggle('open'));
}
// rendre le menu responsive
document.addEventListener('click', function (event) {
    const sideMenu = document.getElementById('sideMenu');
    const menuMask = document.getElementById('menu-mask');
    const menuToggle = document.querySelector('.menu-toggle');

    const isClickInsideMenu = sideMenu.contains(event.target);
    const isClickOnToggle = menuToggle.contains(event.target);

    if (!isClickInsideMenu && !isClickOnToggle && sideMenu.classList.contains('active')) {
        toggleMenu();
    }
});

const user = JSON.parse(localStorage.getItem('user') || '{}');
if (user.firstName && user.lastName) {
    const userNameElement = document.getElementById('userName');
    if (userNameElement) {
        userNameElement.innerText = user.firstName + ' ' + user.lastName;
    }
}

// Ici nous recherchons l'élément de la barre de recherche
document.addEventListener('DOMContentLoaded', () => {
    const input = document.getElementById("searchInput");
    const tableBody = document.querySelector("tbody");

    if (!input || !tableBody) return;

    input.addEventListener("input", async (event) => {
        const query = event.target.value;

        try {
            const response = await fetch(`/admin-dashboard/search?query=${encodeURIComponent(query)}`);
            const users = await response.json();

            tableBody.innerHTML = "";

            if (users.length === 0) {
                tableBody.innerHTML = `
                    <tr>
                        <td colspan="6" class="text-center text-gray-500 py-4">
                            Aucun utilisateur trouvé.
                        </td>
                    </tr>`;
                return;
            }

            for (const user of users) {
                tableBody.innerHTML += `
                    <tr class="border-b text-center hover:bg-blue-50">
                        <td class="px-4 py-3">${user.lastName}</td>
                        <td class="px-4 py-3">${user.firstName}</td>
                        <td class="px-4 py-3">${user.mail}</td>
                        <td class="px-4 py-3">${user.admin ? 'Oui' : 'Non'}</td>
                        <td class="px-4 py-3">${user.active ? 'Oui' : 'Non'}</td>
                        <td class="px-4 py-3 space-x-2">
                            <a href="/admin-dashboard/users/${user.id}/modifier"
                               class="bg-blue-600 text-white px-3 py-1 rounded hover:bg-blue-700">Modifier</a>
                            <form action="/admin-dashboard/users/${user.id}/desactiver" method="post" class="inline-block">
                                <button type="submit"
                                        class="bg-yellow-500 text-white px-3 py-1 rounded hover:bg-yellow-600"
                                        ${!user.active ? 'disabled' : ''}>
                                    Désactiver
                                </button>
                            </form>
                            <form action="/admin-dashboard/users/${user.id}/supprimer" method="post" class="inline-block"
                                  onsubmit="return confirm('Êtes-vous sûr de vouloir supprimer cet utilisateur ?');">
                                <button type="submit"
                                        class="bg-red-600 text-white px-3 py-1 rounded hover:bg-red-700">Supprimer</button>
                            </form>
                        </td>
                    </tr>`;
            }
        } catch (e) {
            console.error("Erreur de recherche :", e);
        }
    });
});

