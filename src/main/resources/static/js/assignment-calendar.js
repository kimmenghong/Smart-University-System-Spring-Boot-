/**
 * Aurelia Global University (AGU) — Assignment Calendar Component
 */
(function () {
    let currentYear = new Date().getFullYear();
    let currentMonth = new Date().getMonth(); // 0-indexed
    let eventsData = [];

    document.addEventListener('DOMContentLoaded', function () {
        const calendarContainer = document.getElementById('assignmentCalendar');
        if (!calendarContainer) return;

        fetchCalendarEvents();
        setupNavigation();
    });

    function fetchCalendarEvents() {
        fetch('/student/assignments/api/calendar-events')
            .then(res => res.json())
            .then(data => {
                eventsData = data || [];
                renderCalendar();
            })
            .catch(err => {
                console.error('Failed to load assignment calendar events:', err);
                eventsData = [];
                renderCalendar();
            });
    }

    function setupNavigation() {
        const prevBtn = document.getElementById('prevMonthBtn');
        const nextBtn = document.getElementById('nextMonthBtn');
        const todayBtn = document.getElementById('todayBtn');

        if (prevBtn) {
            prevBtn.addEventListener('click', function () {
                currentMonth--;
                if (currentMonth < 0) {
                    currentMonth = 11;
                    currentYear--;
                }
                renderCalendar();
            });
        }

        if (nextBtn) {
            nextBtn.addEventListener('click', function () {
                currentMonth++;
                if (currentMonth > 11) {
                    currentMonth = 0;
                    currentYear++;
                }
                renderCalendar();
            });
        }

        if (todayBtn) {
            todayBtn.addEventListener('click', function () {
                const now = new Date();
                currentYear = now.getFullYear();
                currentMonth = now.getMonth();
                renderCalendar();
            });
        }
    }

    function renderCalendar() {
        const titleEl = document.getElementById('calendarMonthTitle');
        const gridEl = document.getElementById('calendarDaysGrid');
        if (!gridEl) return;

        const monthNames = [
            'January', 'February', 'March', 'April', 'May', 'June',
            'July', 'August', 'September', 'October', 'November', 'December'
        ];

        if (titleEl) {
            titleEl.textContent = `${monthNames[currentMonth]} ${currentYear}`;
        }

        gridEl.innerHTML = '';

        const firstDayOfMonth = new Date(currentYear, currentMonth, 1).getDay(); // 0 is Sunday
        const daysInMonth = new Date(currentYear, currentMonth + 1, 0).getDate();
        const daysInPrevMonth = new Date(currentYear, currentMonth, 0).getDate();

        const today = new Date();
        const isCurrentMonth = today.getFullYear() === currentYear && today.getMonth() === currentMonth;

        // Leading days from previous month
        for (let i = firstDayOfMonth - 1; i >= 0; i--) {
            const dayNum = daysInPrevMonth - i;
            const cell = createDayCell(dayNum, true, false);
            gridEl.appendChild(cell);
        }

        // Days of current month
        for (let day = 1; day <= daysInMonth; day++) {
            const isToday = isCurrentMonth && today.getDate() === day;
            const cell = createDayCell(day, false, isToday);

            // Find events for this day
            const dateStr = `${currentYear}-${String(currentMonth + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
            const dayEvents = eventsData.filter(ev => {
                if (!ev.start) return false;
                return ev.start.startsWith(dateStr);
            });

            dayEvents.forEach(ev => {
                const chip = document.createElement('a');
                chip.className = 'calendar-event-chip';
                chip.href = ev.url || `/student/assignments/${ev.id}`;
                chip.style.backgroundColor = ev.color || '#0d6efd';
                chip.title = `${ev.courseCode || ''}: ${ev.title} (Due: ${ev.timeDisplay || ''})`;
                chip.innerHTML = `<strong>${ev.courseCode ? ev.courseCode + ': ' : ''}</strong>${escapeHtml(ev.title)}`;
                cell.appendChild(chip);
            });

            gridEl.appendChild(cell);
        }

        // Trailing days for complete grid (multiple of 7)
        const totalRendered = firstDayOfMonth + daysInMonth;
        const trailingDays = (7 - (totalRendered % 7)) % 7;
        for (let i = 1; i <= trailingDays; i++) {
            const cell = createDayCell(i, true, false);
            gridEl.appendChild(cell);
        }
    }

    function createDayCell(dayNum, isOtherMonth, isToday) {
        const cell = document.createElement('div');
        cell.className = 'calendar-day-cell' + (isOtherMonth ? ' other-month' : '') + (isToday ? ' today' : '');

        const numSpan = document.createElement('span');
        numSpan.className = 'calendar-day-number';
        numSpan.textContent = dayNum;
        cell.appendChild(numSpan);

        return cell;
    }

    function escapeHtml(text) {
        if (!text) return '';
        return text.replace(/&/g, '&amp;')
                   .replace(/</g, '&lt;')
                   .replace(/>/g, '&gt;')
                   .replace(/"/g, '&quot;');
    }
})();

