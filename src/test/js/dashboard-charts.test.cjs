const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');

test('failed analytics requests show an unavailable message without fabricated grades', async () => {
    let ready;
    let chartCreations = 0;
    const replacements = [];
    function Chart() { chartCreations++; }
    Chart.defaults = { font: {} };
    Chart.getChart = () => null;
    const context = {
        Chart, URLSearchParams, console: { warn() {} },
        window: { location: { search: '' } },
        fetch: async () => ({ ok: false, status: 403 }),
        document: {
            addEventListener: (_, callback) => { ready = callback; },
            getElementById: () => null,
            querySelectorAll: (selector) => {
                assert.equal(selector, '#performanceChart, #subjectChart, #attendanceChart, #gradeDistChart');
                return [{ replaceWith(message) { replacements.push(message); } }];
            },
            createElement: () => ({})
        }
    };
    vm.runInNewContext(fs.readFileSync('src/main/resources/static/js/dashboard-charts.js', 'utf8'), context);
    ready();
    await new Promise(resolve => setImmediate(resolve));
    assert.equal(chartCreations, 0);
    assert.equal(replacements.length, 1);
    assert.equal(replacements[0].textContent, 'Analytics unavailable. Please try again later.');
});
