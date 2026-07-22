/**
 * app.js
 * -----------------------------------------------------------------------
 * Shared client-side helper functions used across module pages
 * (delete confirmations, alert auto-dismiss, etc). Module-specific
 * scripts live in their own view files.
 * -----------------------------------------------------------------------
 */

/**
 * Shows a confirmation dialog before submitting a delete form.
 * Usage: <form onsubmit="return confirmDelete('this candidate')">
 */
function confirmDelete(entityLabel) {
    return confirm("Are you sure you want to delete " + entityLabel + "? This action cannot be undone.");
}
