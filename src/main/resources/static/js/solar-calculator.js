(function () {
    'use strict';

    var API_URL = '/api/estimates';
    var MAX_PANEL_ICONS = 60;
    var FIELDS = ['customerName', 'email', 'phone', 'city', 'rooftopAreaSqm', 'monthlyBill'];

    var form = document.getElementById('estimate-form');
    var btn = document.getElementById('submit-btn');
    var btnLabel = btn.querySelector('.btn-label');
    var formError = document.getElementById('form-error');
    var emptyState = document.getElementById('empty-state');
    var resultBody = document.getElementById('result-body');

    var inr = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 });
    var num = new Intl.NumberFormat('en-IN', { maximumFractionDigits: 2 });

    function setText(id, value) { document.getElementById(id).textContent = value; }

    function clearErrors() {
        formError.hidden = true;
        formError.textContent = '';
        FIELDS.forEach(function (f) {
            document.getElementById('err-' + f).textContent = '';
            document.getElementById(f).classList.remove('invalid');
        });
    }

    function showFieldError(field, message) {
        var err = document.getElementById('err-' + field);
        var input = document.getElementById(field);
        if (!err || !input) { return false; }
        err.textContent = message;
        input.classList.add('invalid');
        return true;
    }

    function showFormError(message) {
        formError.textContent = message;
        formError.hidden = false;
    }

    function setLoading(on) {
        btn.disabled = on;
        btn.classList.toggle('loading', on);
        btnLabel.textContent = on ? 'Calculating…' : 'Calculate my solar plan';
    }

    function numberOrNull(value) {
        var v = String(value).trim();
        if (v === '') { return null; }
        var n = Number(v);
        return Number.isFinite(n) ? n : NaN;
    }

    function readPayload() {
        return {
            customerName: form.customerName.value.trim(),
            email: form.email.value.trim(),
            phone: form.phone.value.trim(),
            city: form.city.value.trim(),
            rooftopAreaSqm: numberOrNull(form.rooftopAreaSqm.value),
            monthlyBill: numberOrNull(form.monthlyBill.value)
        };
    }

    // Quick checks so obvious mistakes are caught before calling the server (the server validates again).
    function clientValidate(p) {
        var ok = true;
        if (p.customerName.length < 2) { showFieldError('customerName', 'Enter your full name'); ok = false; }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(p.email)) { showFieldError('email', 'Enter a valid email address'); ok = false; }
        if (!/^(\+91[\- ]?)?[6-9]\d{9}$/.test(p.phone)) { showFieldError('phone', 'Enter a valid 10-digit Indian mobile number'); ok = false; }
        if (p.city.length < 2) { showFieldError('city', 'Enter your city'); ok = false; }
        if (p.rooftopAreaSqm === null || Number.isNaN(p.rooftopAreaSqm) || p.rooftopAreaSqm < 5) {
            showFieldError('rooftopAreaSqm', 'Enter an area of at least 5 square metres'); ok = false;
        }
        if (Number.isNaN(p.monthlyBill) || (p.monthlyBill !== null && p.monthlyBill < 0)) {
            showFieldError('monthlyBill', 'Enter a valid bill amount or leave it blank'); ok = false;
        }
        return ok;
    }

    function drawRoof(count) {
        var roof = document.getElementById('roof');
        var note = document.getElementById('roof-note');
        roof.textContent = '';
        var shown = Math.min(count, MAX_PANEL_ICONS);
        for (var i = 0; i < shown; i++) { roof.appendChild(document.createElement('i')); }
        if (count > shown) {
            note.textContent = 'Showing ' + shown + ' of ' + count + ' panels';
            note.hidden = false;
        } else {
            note.hidden = true;
        }
    }

    function renderResult(r) {
        setText('r-capacity', num.format(r.systemCapacityKw));
        setText('r-panels', num.format(r.panelCount));
        setText('r-usable', num.format(r.usableAreaSqm));
        setText('r-daily', num.format(r.dailyGenerationKwh) + ' kWh');
        setText('r-monthly', num.format(r.monthlyGenerationKwh) + ' kWh');
        setText('r-annual', num.format(r.annualGenerationKwh) + ' kWh');
        setText('r-cost', inr.format(r.installationCostInr));
        setText('r-savings', inr.format(r.annualSavingsInr) + ' / year');
        setText('r-payback', r.paybackYears == null ? 'Not available' : num.format(r.paybackYears) + ' years');
        setText('r-ref', 'Estimate reference #' + r.id);
        drawRoof(r.panelCount);
        emptyState.hidden = true;
        resultBody.hidden = false;
        if (window.matchMedia('(max-width: 860px)').matches) {
            document.getElementById('results').scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
    }

    function handleApiError(status, body) {
        if (body && body.fieldErrors) {
            var unplaced = [];
            Object.keys(body.fieldErrors).forEach(function (field) {
                if (!showFieldError(field, body.fieldErrors[field])) { unplaced.push(body.fieldErrors[field]); }
            });
            if (unplaced.length) { showFormError(unplaced.join(' ')); }
            return;
        }
        if (body && body.message) { showFormError(body.message); return; }
        showFormError('Could not calculate your estimate (error ' + status + '). Please try again.');
    }

    form.addEventListener('submit', function (event) {
        event.preventDefault();
        clearErrors();
        var payload = readPayload();
        if (!clientValidate(payload)) { return; }

        setLoading(true);
        fetch(API_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
            body: JSON.stringify(payload)
        })
            .then(function (res) {
                return res.json().catch(function () { return null; }).then(function (body) {
                    return { ok: res.ok, status: res.status, body: body };
                });
            })
            .then(function (out) {
                if (out.ok && out.body) { renderResult(out.body); }
                else { handleApiError(out.status, out.body); }
            })
            .catch(function () {
                showFormError('Could not reach the server. Check your connection and try again.');
            })
            .then(function () { setLoading(false); });
    });
})();
