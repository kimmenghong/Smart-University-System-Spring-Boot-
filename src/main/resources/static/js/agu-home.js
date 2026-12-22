/**
 * Aurelia Global University (AGU) — Public Homepage Interactions
 */

document.addEventListener('DOMContentLoaded', function () {
  'use strict';

  // 1. Mobile Menu Drawer Toggle
  var menuToggle = document.getElementById('aguMenuToggle');
  var navLinks = document.getElementById('aguNavLinks');
  var menuClose = document.getElementById('aguMenuClose');
  var menuBackdrop = document.getElementById('aguMenuBackdrop');

  function openMenu() {
    if (navLinks) {
      navLinks.classList.add('show');
      if (menuBackdrop) menuBackdrop.classList.add('show');
      document.body.style.overflow = 'hidden';
    }
  }

  function closeMenu() {
    if (navLinks) {
      navLinks.classList.remove('show');
      if (menuBackdrop) menuBackdrop.classList.remove('show');
      document.body.style.overflow = '';
    }
  }

  if (menuToggle) {
    menuToggle.addEventListener('click', function (e) {
      e.preventDefault();
      openMenu();
    });
  }

  if (menuClose) {
    menuClose.addEventListener('click', function (e) {
      e.preventDefault();
      closeMenu();
    });
  }

  if (menuBackdrop) {
    menuBackdrop.addEventListener('click', function () {
      closeMenu();
    });
  }

  // Close menu on pressing ESC
  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
      closeMenu();
    }
  });

  // Close mobile drawer when a link is clicked
  var links = document.querySelectorAll('.agu-nav-link');
  links.forEach(function (link) {
    link.addEventListener('click', function () {
      closeMenu();
    });
  });

  // 2. Sticky Header Shadow on Scroll
  var header = document.querySelector('.agu-header');
  window.addEventListener('scroll', function () {
    if (header) {
      if (window.scrollY > 20) {
        header.classList.add('scrolled');
      } else {
        header.classList.remove('scrolled');
      }
    }
  }, { passive: true });

  // 3. Smooth Scrolling for Anchor Links with Header Offset
  var anchorLinks = document.querySelectorAll('a[href^="#"]');
  anchorLinks.forEach(function (anchor) {
    anchor.addEventListener('click', function (e) {
      var targetId = this.getAttribute('href');
      if (targetId && targetId !== '#') {
        var targetElement = document.querySelector(targetId);
        if (targetElement) {
          e.preventDefault();
          var headerOffset = 80;
          var elementPosition = targetElement.getBoundingClientRect().top;
          var offsetPosition = elementPosition + window.pageYOffset - headerOffset;

          window.scrollTo({
            top: offsetPosition,
            behavior: 'smooth'
          });
        }
      }
    });
  });

  // 4. Contact Inquiry Form Handler
  var contactForm = document.getElementById('aguContactForm');
  var toastSuccess = document.getElementById('contactSuccessToast');

  if (contactForm) {
    contactForm.addEventListener('submit', function (e) {
      e.preventDefault();
      
      var nameInput = document.getElementById('contactName');
      var emailInput = document.getElementById('contactEmail');
      var messageInput = document.getElementById('contactMessage');
      
      if (!nameInput.value.trim() || !emailInput.value.trim() || !messageInput.value.trim()) {
        alert('Please fill in all required fields before submitting.');
        return;
      }

      // Display friendly success message
      contactForm.style.display = 'none';
      if (toastSuccess) {
        toastSuccess.style.display = 'block';
      }
    });
  }
});
