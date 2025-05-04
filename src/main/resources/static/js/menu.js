function toggleMenu() {
    const sideMenu = document.getElementById('sideMenu');
    const menuMask = document.getElementById('menu-mask');
    const bars = document.querySelectorAll('.menu-toggle .bar');

    sideMenu.classList.toggle('active');
    menuMask.style.display = sideMenu.classList.contains('active') ? 'block' : 'none';
    bars.forEach(bar => bar.classList.toggle('open'));
}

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
