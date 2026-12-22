/**
 * AGU SUMS — Phase 6 Step 6: GPA Trends and Analytics Charting
 * Aurelia Global University (AGU)
 */
(function() {
    'use strict';

    function initGpaProgressionChart(canvasId, semesters, semesterGpas, cumulativeGpas) {
        var canvas = document.getElementById(canvasId);
        if (!canvas || typeof Chart === 'undefined') return;

        var ctx = canvas.getContext('2d');
        new Chart(ctx, {
            type: 'line',
            data: {
                labels: semesters,
                datasets: [
                    {
                        label: 'Semester GPA',
                        data: semesterGpas,
                        borderColor: '#2563eb',
                        backgroundColor: 'rgba(37, 99, 235, 0.1)',
                        borderWidth: 2,
                        tension: 0.2,
                        pointBackgroundColor: '#2563eb',
                        pointRadius: 5
                    },
                    {
                        label: 'Cumulative GPA (CGPA)',
                        data: cumulativeGpas,
                        borderColor: '#c5a059',
                        backgroundColor: 'rgba(197, 160, 89, 0.1)',
                        borderWidth: 3,
                        borderDash: [5, 5],
                        tension: 0.2,
                        pointBackgroundColor: '#c5a059',
                        pointRadius: 5
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: {
                    y: {
                        min: 0.0,
                        max: 4.0,
                        ticks: {
                            stepSize: 0.5
                        },
                        title: {
                            display: true,
                            text: 'Grade Point Average (0.00 – 4.00)'
                        }
                    },
                    x: {
                        title: {
                            display: true,
                            text: 'Enrolled Academic Terms'
                        }
                    }
                },
                plugins: {
                    tooltip: {
                        callbacks: {
                            label: function(context) {
                                return context.dataset.label + ': ' + Number(context.raw).toFixed(2);
                            }
                        }
                    },
                    legend: {
                        position: 'top',
                        labels: {
                            font: {
                                family: "'Inter', sans-serif",
                                size: 12
                            }
                        }
                    }
                }
            }
        });
    }

    window.AguGpaCharts = {
        initGpaProgressionChart: initGpaProgressionChart
    };
})();

