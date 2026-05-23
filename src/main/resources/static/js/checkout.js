let appliedPromo = '';
let discountAmount = 0;
let pointsDiscountAmount = 0;

function toggleAddress() {
    const checked = document.querySelector('input[name="deliveryType"]:checked');
    if (!checked) return;
    const block = document.getElementById('address-block');
    if (block) block.style.display = checked.value === 'DELIVERY' ? 'block' : 'none';
}

// Перевірка промокоду
function checkPromo() {
    const codeEl = document.getElementById('promo-input');
    const code = codeEl ? codeEl.value.trim() : '';
    const total = getSubtotal();
    const resultEl = document.getElementById('promo-result');

    if (!code) {
        if (resultEl) resultEl.innerHTML = '<span class="text-danger">Введіть промокод</span>';
        return;
    }

    fetch('/api/promo/check', {
        method: 'POST',
        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
        body: 'code=' + encodeURIComponent(code) + '&total=' + total
    })
    .then(function(r) { return r.json(); })
    .then(function(data) {
        if (data.success) {
            appliedPromo = code;
            discountAmount = parseFloat(data.discountAmount);
            if (resultEl) resultEl.innerHTML =
                '<span class="text-success"><i class="bi bi-check-circle"></i> Знижка ' +
                data.discount + '% — мінус ' + data.discountAmount + ' грн!</span>';
            const discRow = document.getElementById('discount-row');
            const discAmt = document.getElementById('discount-amount');
            if (discRow) discRow.style.display = 'flex';
            if (discAmt) discAmt.textContent = '-' + data.discountAmount + ' грн';
            recalcTotal();
        } else {
            appliedPromo = '';
            discountAmount = 0;
            if (resultEl) resultEl.innerHTML =
                '<span class="text-danger"><i class="bi bi-x-circle"></i> ' + data.message + '</span>';
            recalcTotal();
        }
    })
    .catch(function() {
        if (resultEl) resultEl.innerHTML = '<span class="text-danger">Помилка з\'єднання</span>';
    });
}

// Застосування балів (10 балів = 1 грн)
function applyPoints() {
    const input = document.getElementById('points-input');
    const resultEl = document.getElementById('points-result');
    const points = parseInt(input ? input.value : 0) || 0;
    const maxPoints = parseInt(input ? input.max : 0) || 0;

    if (points > maxPoints) {
        input.value = maxPoints;
        return applyPoints();
    }

    if (points > 0) {
        pointsDiscountAmount = points * 0.1;
        if (resultEl) resultEl.innerHTML =
            '<span class="text-info"><i class="bi bi-star-fill"></i> Знижка балами: -' +
            pointsDiscountAmount.toFixed(2) + ' грн</span>';
        const row = document.getElementById('points-discount-row');
        const amt = document.getElementById('points-discount-amount');
        if (row) row.style.display = 'flex';
        if (amt) amt.textContent = '-' + pointsDiscountAmount.toFixed(2) + ' грн';
    } else {
        pointsDiscountAmount = 0;
        if (resultEl) resultEl.innerHTML = '';
        const row = document.getElementById('points-discount-row');
        if (row) row.style.display = 'none';
    }
    recalcTotal();
}

function recalcTotal() {
    const sub = getSubtotal();
    const total = Math.max(0, sub - discountAmount - pointsDiscountAmount);
    const elSub = document.getElementById('subtotal');
    const elTotal = document.getElementById('total-price');
    if (elSub) elSub.textContent = sub.toFixed(2) + ' грн';
    if (elTotal) elTotal.textContent = total.toFixed(2) + ' грн';
}

// Завантаження балів юзера
function initPoints() {
    fetch('/api/user/points')
    .then(function(r) { return r.json(); })
    .then(function(data) {
        if (data.points && data.points > 0) {
            const block = document.getElementById('points-block');
            const badge = document.getElementById('user-points-badge');
            const input = document.getElementById('points-input');
            if (block) block.style.display = 'block';
            if (badge) badge.textContent = data.points + ' балів';
            if (input) input.max = data.points;
        }
    })
    .catch(function() {});
}

// Відправка замовлення
function submitOrder() {
    if (Object.keys(cart).length === 0) {
        alert('Кошик порожній!');
        return;
    }
    const checked = document.querySelector('input[name="deliveryType"]:checked');
    const delivery = checked ? checked.value : 'PICKUP';
    const addressEl = document.getElementById('address-input');
    const address = addressEl ? addressEl.value : '';

    if (delivery === 'DELIVERY' && !address.trim()) {
        alert('Вкажіть адресу доставки!');
        return;
    }

    const pointsInput = document.getElementById('points-input');
    const points = pointsInput ? (parseInt(pointsInput.value) || 0) : 0;

    document.getElementById('form-delivery').value = delivery;
    document.getElementById('form-address').value = address;
    document.getElementById('form-promo').value = appliedPromo;
    document.getElementById('form-points').value = points;

    const formItems = document.getElementById('form-items');
    if (formItems) {
        formItems.innerHTML = '';
        Object.entries(cart).forEach(function(entry) {
            const input = document.createElement('input');
            input.type = 'hidden';
            input.name = 'cart_' + entry[0];
            input.value = entry[1].qty;
            formItems.appendChild(input);
        });
    }

    localStorage.removeItem('cart');
    document.getElementById('order-form').submit();
}

document.addEventListener('DOMContentLoaded', function() {
    initPoints();
});
