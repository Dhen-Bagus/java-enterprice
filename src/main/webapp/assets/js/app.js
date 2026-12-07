/* PUSTAKA KAMPUS — interaksi UI */
(function () {
    'use strict';

    document.addEventListener('DOMContentLoaded', function () {
        initSidebar();
        initNav();
        initFlash();
        initConfirm();
        initAutoSubmit();
        initPasswordToggle();
    });

    function initSidebar() {
        var sidebar = document.querySelector('.sidebar');
        var burger = document.querySelector('[data-sidebar-toggle]');
        if (!sidebar || !burger) return;

        var backdrop = document.createElement('div');
        backdrop.className = 'sidebar-backdrop';
        document.body.appendChild(backdrop);

        function close() {
            sidebar.classList.remove('open');
            backdrop.classList.remove('show');
            document.body.style.overflow = '';
        }

        burger.addEventListener('click', function () {
            var open = sidebar.classList.toggle('open');
            backdrop.classList.toggle('show', open);
            document.body.style.overflow = open ? 'hidden' : '';
        });
        backdrop.addEventListener('click', close);
        sidebar.querySelectorAll('a').forEach(function (a) {
            a.addEventListener('click', function () {
                if (window.innerWidth <= 980) close();
            });
        });
        window.addEventListener('resize', function () {
            if (window.innerWidth > 980) close();
        });
    }

    function initNav() {
        var toggle = document.querySelector('[data-nav-toggle]');
        var links = document.querySelector('.nav-links');
        if (!toggle || !links) return;
        toggle.addEventListener('click', function () {
            links.classList.toggle('open');
        });
    }

    function initFlash() {
        document.querySelectorAll('.alert[data-auto-dismiss]').forEach(function (el) {
            var timer = setTimeout(function () {
                el.style.transition = 'opacity .4s ease, transform .4s ease';
                el.style.opacity = '0';
                el.style.transform = 'translateY(-6px)';
                setTimeout(function () { el.remove(); }, 420);
            }, 6500);
            var close = el.querySelector('.alert-close');
            if (close) {
                close.addEventListener('click', function () {
                    clearTimeout(timer);
                    el.remove();
                });
            }
        });
    }

    function initConfirm() {
        document.querySelectorAll('[data-confirm]').forEach(function (el) {
            var message = el.getAttribute('data-confirm');
            if (el.tagName === 'FORM') {
                el.addEventListener('submit', function (e) {
                    if (!window.confirm(message)) e.preventDefault();
                });
            } else {
                el.addEventListener('click', function (e) {
                    if (!window.confirm(message)) e.preventDefault();
                });
            }
        });
    }

    function initAutoSubmit() {
        document.querySelectorAll('[data-auto-submit]').forEach(function (el) {
            el.addEventListener('change', function () {
                var form = el.closest('form');
                if (form) form.submit();
            });
        });
    }

    function initPasswordToggle() {
        document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var target = document.getElementById(btn.getAttribute('data-toggle-password'));
                if (!target) return;
                var show = target.type === 'password';
                target.type = show ? 'text' : 'password';
                btn.setAttribute('aria-label', show ? 'Sembunyikan password' : 'Tampilkan password');
            });
        });
    }
})();
