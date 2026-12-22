/**
 * SUMS Premium Dashboard JavaScript
 * Interactive components, mobile sidebar drawer, task checking, keyboard accessibility,
 * and seamless UI feedback for Smart University Management System.
 */
document.addEventListener('DOMContentLoaded', function () {
    'use strict';

    // ==========================================================================
    // 1. Mobile Sidebar Drawer Toggle & Focus Management
    // ==========================================================================
    const sidebar = document.getElementById('sumsSidebar');
    const toggleBtn = document.getElementById('btnSidebarToggle');
    const closeBtn = document.getElementById('btnSidebarClose');
    const backdrop = document.querySelector('.sidebar-backdrop');

    function openSidebar() {
        if (!sidebar) return;
        sidebar.classList.add('open');
        if (backdrop) backdrop.classList.add('active');
        if (toggleBtn) toggleBtn.setAttribute('aria-expanded', 'true');
        document.body.style.overflow = 'hidden';

        // Focus close button inside drawer for keyboard accessibility
        if (closeBtn) {
            closeBtn.focus();
        }
    }

    function closeSidebar() {
        if (!sidebar) return;
        sidebar.classList.remove('open');
        if (backdrop) backdrop.classList.remove('active');
        if (toggleBtn) {
            toggleBtn.setAttribute('aria-expanded', 'false');
            toggleBtn.focus();
        }
        document.body.style.overflow = '';
    }

    if (toggleBtn) {
        toggleBtn.addEventListener('click', function (e) {
            e.stopPropagation();
            if (sidebar && sidebar.classList.contains('open')) {
                closeSidebar();
            } else {
                openSidebar();
            }
        });
    }

    if (closeBtn) {
        closeBtn.addEventListener('click', closeSidebar);
    }

    if (backdrop) {
        backdrop.addEventListener('click', closeSidebar);
    }

    // Close on Escape Key (WCAG)
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape' && sidebar && sidebar.classList.contains('open')) {
            closeSidebar();
        }
    });

    // ==========================================================================
    // 2. Interactive Task Checklist with Live Counter
    // ==========================================================================
    const taskCheckboxes = document.querySelectorAll('.task-checkbox');
    const taskCountBadge = document.querySelector('.widget-header .badge.bg-primary');

    function updateTaskBadge() {
        if (!taskCountBadge) return;
        const total = taskCheckboxes.length;
        const remaining = Array.from(taskCheckboxes).filter(cb => !cb.checked).length;
        taskCountBadge.textContent = remaining + ' of ' + total + ' Remaining';
    }

    taskCheckboxes.forEach(function (checkbox) {
        checkbox.addEventListener('change', function () {
            const taskItem = this.closest('.task-item');
            if (taskItem) {
                if (this.checked) {
                    taskItem.classList.add('completed');
                } else {
                    taskItem.classList.remove('completed');
                }
            }
            updateTaskBadge();
        });
    });

    // Initial badge update
    if (taskCheckboxes.length > 0) {
        updateTaskBadge();
    }

    // ==========================================================================
    // 3. Search Form Keyboard & Clear Support
    // ==========================================================================
    const searchForm = document.querySelector('.topbar-search-form');
    const searchInput = document.getElementById('topbarSearchInput');

    if (searchForm && searchInput) {
        searchForm.addEventListener('submit', function (e) {
            const query = searchInput.value.trim();
            if (query.length === 0) {
                e.preventDefault();
                searchInput.focus();
            }
        });
    }

    // ==========================================================================
    // 4. Smooth Anchor Scrolling for Internal Links
    // ==========================================================================
    document.querySelectorAll('a[href^="#"]').forEach(function (anchor) {
        anchor.addEventListener('click', function (e) {
            const targetId = this.getAttribute('href');
            if (targetId && targetId !== '#') {
                const target = document.querySelector(targetId);
                if (target) {
                    e.preventDefault();
                    target.scrollIntoView({ behavior: 'smooth', block: 'start' });
                    // Close sidebar if clicking from mobile sidebar
                    if (sidebar && sidebar.classList.contains('open')) {
                        closeSidebar();
                    }
                }
            }
        });
    });

    // ==========================================================================
    // 5. Dismissible Alerts with Smooth Fade-out
    // ==========================================================================
    const dismissibleAlerts = document.querySelectorAll('.alert-dismissible');
    dismissibleAlerts.forEach(function (alert) {
        const closeBtn = alert.querySelector('.btn-close');
        if (closeBtn) {
            closeBtn.addEventListener('click', function () {
                alert.style.transition = 'opacity 0.25s ease, transform 0.25s ease';
                alert.style.opacity = '0';
                alert.style.transform = 'translateY(-6px)';
                setTimeout(function () {
                    if (alert.parentNode) alert.parentNode.removeChild(alert);
                }, 260);
            });
        }
    });

    // ==========================================================================
    // 6. Interactive Coming Soon Modal Trigger for Preview Elements
    // ==========================================================================
    const comingSoonElements = document.querySelectorAll('.js-coming-soon');
    const comingSoonModal = document.getElementById('comingSoonModal');

    if (comingSoonElements.length > 0 && comingSoonModal && window.bootstrap) {
        const modalInstance = new bootstrap.Modal(comingSoonModal);
        comingSoonElements.forEach(function (el) {
            el.addEventListener('click', function (e) {
                e.preventDefault();
                const featureName = this.getAttribute('data-feature-name') || 'This academic module';
                const modalFeatureTitle = document.getElementById('comingSoonFeatureTitle');
                if (modalFeatureTitle) {
                    modalFeatureTitle.textContent = featureName;
                }
                modalInstance.show();
            });
        });
    }
});
