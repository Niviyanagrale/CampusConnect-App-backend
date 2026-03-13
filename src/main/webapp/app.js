// =============================================
//  CampusConnect — Shared JS Utilities
//  app.js
// =============================================

/**
 * Show a toast notification at bottom-right.
 * @param {string} msg
 * @param {'success'|'error'} type
 */
function showToast(msg, type = 'success') {
  const toast = document.getElementById('toast');
  if (!toast) return;
  toast.textContent = msg;
  toast.className = `toast ${type} show`;
  setTimeout(() => { toast.classList.remove('show'); }, 3000);
}

/**
 * Format date string nicely.
 */
function formatDate(iso) {
  if (!iso) return '—';
  return new Date(iso).toLocaleDateString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric'
  });
}

/**
 * Base API URL — change this to match your servlet deployment.
 */
const API_BASE = '/CampusConnect/api';
