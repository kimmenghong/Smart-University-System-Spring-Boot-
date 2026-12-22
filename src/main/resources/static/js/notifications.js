/**
 * SUMS Notifications Manager
 * Handles unread badge polling, marking notifications read, and interactive feeds.
 */
document.addEventListener('DOMContentLoaded', function () {
    const badge = document.getElementById('topbarNotificationBadge');
    if (badge) {
        fetch('/notifications/unread-count')
            .then(res => res.json())
            .then(data => {
                if (data && typeof data.unreadCount === 'number') {
                    if (data.unreadCount > 0) {
                        badge.textContent = data.unreadCount;
                        badge.style.display = 'inline-block';
                    } else {
                        badge.style.display = 'none';
                    }
                }
            })
            .catch(() => {});
    }
});
