/**
 * SUMS Dashboard Chart.js Integration
 * Fetches analytics from /dashboard/api/analytics and renders 4 responsive academic charts.
 * Adheres to Step 8:
 * - Destroys existing chart instances before recreating
 * - Only initializes when canvas exists
 * - Gracefully handles empty states and missing database records without console errors
 * - Accessible font sizing, tooltips, and WCAG-conscious colors
 */
document.addEventListener('DOMContentLoaded', function () {
    'use strict';

    if (typeof Chart === 'undefined') {
        console.warn('Chart.js library is not loaded.');
        return;
    }

    // Modern Typography & Base Styling
    Chart.defaults.font.family = "'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif";
    Chart.defaults.color = '#64748B';

    // Extract studentId from select element or URL if present
    const selector = document.getElementById('studentSelector');
    let studentId = selector ? selector.value : '';
    if (!studentId) {
        const urlParams = new URLSearchParams(window.location.search);
        studentId = urlParams.get('studentId') || '';
    }

    const apiUrl = studentId ? ('/dashboard/api/analytics?studentId=' + encodeURIComponent(studentId)) : '/dashboard/api/analytics';

    fetch(apiUrl)
        .then(function (res) {
            if (!res.ok) throw new Error('API status: ' + res.status);
            return res.json();
        })
        .then(function (data) {
            renderCharts(data);
        })
        .catch(function (err) {
            console.warn('Academic analytics could not be loaded:', err.message);
            document.querySelectorAll('#performanceChart, #subjectChart, #attendanceChart, #gradeDistChart').forEach(function (canvas) {
                const message = document.createElement('p');
                message.className = 'text-muted text-center';
                message.textContent = 'Analytics unavailable. Please try again later.';
                canvas.replaceWith(message);
            });
        });

    /**
     * Helper to safely destroy and re-create a chart instance on a canvas.
     */
    function safeCreateChart(canvasId, config) {
        const canvas = document.getElementById(canvasId);
        if (!canvas) return null;

        // Destroy any existing chart instance on this canvas
        const existingChart = Chart.getChart(canvas);
        if (existingChart) {
            existingChart.destroy();
        }

        return new Chart(canvas, config);
    }

    function renderCharts(data) {
        if (!data) return;

        // 1. Overall Academic Performance Doughnut
        if (data.performanceLabels && data.performanceData && data.performanceData.length > 0) {
            safeCreateChart('performanceChart', {
                type: 'doughnut',
                data: {
                    labels: data.performanceLabels,
                    datasets: [{
                        data: data.performanceData,
                        backgroundColor: ['#0759D3', '#16A34A', '#F59E0B', '#E2E8F0'],
                        borderWidth: 2,
                        borderColor: '#FFFFFF',
                        hoverOffset: 5
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '72%',
                    plugins: {
                        legend: {
                            position: 'bottom',
                            labels: {
                                boxWidth: 12,
                                padding: 14,
                                font: { size: 12, weight: '500' }
                            }
                        },
                        tooltip: {
                            callbacks: {
                                label: function (context) {
                                    return ' ' + context.label + ': ' + context.raw + '%';
                                }
                            }
                        }
                    }
                }
            });
        }

        // 2. Subject Performance Horizontal Bar
        if (data.subjectLabels && data.subjectScores && data.subjectScores.length > 0) {
            safeCreateChart('subjectChart', {
                type: 'bar',
                data: {
                    labels: data.subjectLabels,
                    datasets: [{
                        label: 'Score (out of 100)',
                        data: data.subjectScores,
                        backgroundColor: [
                            'rgba(7, 89, 211, 0.85)',
                            'rgba(22, 163, 74, 0.85)',
                            'rgba(2, 132, 199, 0.85)',
                            'rgba(245, 158, 11, 0.85)',
                            'rgba(147, 51, 234, 0.85)'
                        ],
                        borderRadius: 6,
                        borderSkipped: false
                    }]
                },
                options: {
                    indexAxis: 'y',
                    responsive: true,
                    maintainAspectRatio: false,
                    scales: {
                        x: {
                            min: 0,
                            max: 100,
                            grid: { color: '#F1F5F9' },
                            ticks: { font: { size: 11 } }
                        },
                        y: {
                            grid: { display: false },
                            ticks: { font: { size: 11, weight: '600' } }
                        }
                    },
                    plugins: {
                        legend: { display: false },
                        tooltip: {
                            callbacks: {
                                label: function (context) {
                                    return ' Score: ' + context.raw + ' / 100';
                                }
                            }
                        }
                    }
                }
            });
        }

        // 3. Monthly Attendance Line Chart
        if (data.attendanceMonths && data.attendanceRates && data.attendanceRates.length > 0) {
            safeCreateChart('attendanceChart', {
                type: 'line',
                data: {
                    labels: data.attendanceMonths,
                    datasets: [{
                        label: 'Attendance Rate (%)',
                        data: data.attendanceRates,
                        borderColor: '#0759D3',
                        backgroundColor: 'rgba(7, 89, 211, 0.08)',
                        borderWidth: 2.5,
                        fill: true,
                        tension: 0.35,
                        pointBackgroundColor: '#0759D3',
                        pointRadius: 4,
                        pointHoverRadius: 6
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    scales: {
                        y: {
                            min: 80,
                            max: 100,
                            grid: { color: '#F1F5F9' },
                            ticks: {
                                callback: function (val) { return val + '%'; },
                                font: { size: 11 }
                            }
                        },
                        x: {
                            grid: { display: false },
                            ticks: { font: { size: 11 } }
                        }
                    },
                    plugins: {
                        legend: { display: false },
                        tooltip: {
                            callbacks: {
                                label: function (context) {
                                    return ' Rate: ' + context.raw + '%';
                                }
                            }
                        }
                    }
                }
            });
        }

        // 4. Grade Distribution Doughnut
        if (data.gradeDistributionLabels && data.gradeDistributionData && data.gradeDistributionData.length > 0) {
            safeCreateChart('gradeDistChart', {
                type: 'doughnut',
                data: {
                    labels: data.gradeDistributionLabels,
                    datasets: [{
                        data: data.gradeDistributionData,
                        backgroundColor: ['#2563EB', '#38BDF8', '#818CF8', '#A78BFA'],
                        borderWidth: 2,
                        borderColor: '#FFFFFF',
                        hoverOffset: 4
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '70%',
                    plugins: {
                        legend: {
                            position: 'bottom',
                            labels: {
                                boxWidth: 12,
                                padding: 14,
                                font: { size: 12, weight: '500' }
                            }
                        }
                    }
                }
            });
        }
    }
});
