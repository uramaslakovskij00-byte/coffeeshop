// Кошик зберігається в localStorage
let cart = JSON.parse(localStorage.getItem('cart')) || {};

// Додати товар до кошика
function addToCart(btn) {
    const id = String(btn.dataset.id);
    const name = btn.dataset.name;
    const price = parseFloat(btn.dataset.price);

    if (!id || !name || isNaN(price)) return;

    if (cart[id]) {
        cart[id].qty += 1;
    } else {
        cart[id] = { name: name, price: price, qty: 1 };
    }

    saveCart();
    updateCartCount();
    showToast(name + ' додано до кошика!');
}

function saveCart() {
    localStorage.setItem('cart', JSON.stringify(cart));
}

function updateCartCount() {
    const total = Object.values(cart).reduce((s, i) => s + i.qty, 0);
    const el = document.getElementById('cart-count');
    if (el) el.textContent = total;
}

function showToast(msg) {
    const toast = document.createElement('div');
    toast.className = 'position-fixed bottom-0 end-0 m-3 alert alert-warning shadow';
    toast.style.zIndex = '9999';
    toast.innerHTML = '<i class="bi bi-cart-check"></i> ' + msg;
    document.body.appendChild(toast);
    setTimeout(() => toast.remove(), 2500);
}

// Рендер таблиці кошика
function renderCart() {
    const tbody = document.getElementById('cart-items');
    const emptyEl = document.getElementById('cart-empty');
    const contentEl = document.getElementById('cart-content');
    if (!tbody) return;

    tbody.innerHTML = '';
    const keys = Object.keys(cart);

    if (keys.length === 0) {
        if (emptyEl) emptyEl.style.display = 'block';
        if (contentEl) contentEl.style.display = 'none';
        return;
    }

    if (emptyEl) emptyEl.style.display = 'none';
    if (contentEl) contentEl.style.display = 'flex';

    keys.forEach(id => {
        const item = cart[id];
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${item.name}</td>
            <td>${item.price.toFixed(2)} грн</td>
            <td>
                <div class="input-group input-group-sm" style="width:120px">
                    <button class="btn btn-outline-secondary" type="button" onclick="changeQty('${id}', -1)">-</button>
                    <input type="text" class="form-control text-center" value="${item.qty}" readonly/>
                    <button class="btn btn-outline-secondary" type="button" onclick="changeQty('${id}', 1)">+</button>
                </div>
            </td>
            <td>${(item.price * item.qty).toFixed(2)} грн</td>
            <td>
                <button class="btn btn-sm btn-outline-danger" type="button" onclick="removeItem('${id}')">
                    <i class="bi bi-trash"></i>
                </button>
            </td>`;
        tbody.appendChild(row);
    });

    updateTotals();
}

function changeQty(id, delta) {
    if (!cart[id]) return;
    cart[id].qty += delta;
    if (cart[id].qty <= 0) delete cart[id];
    saveCart();
    updateCartCount();
    renderCart();
}

function removeItem(id) {
    delete cart[id];
    saveCart();
    updateCartCount();
    renderCart();
}

function getSubtotal() {
    return Object.values(cart).reduce((s, i) => s + i.price * i.qty, 0);
}

function updateTotals(discountAmount) {
    const sub = getSubtotal();
    const disc = discountAmount || 0;
    const total = sub - disc;
    const elSub = document.getElementById('subtotal');
    const elTotal = document.getElementById('total-price');
    if (elSub) elSub.textContent = sub.toFixed(2) + ' грн';
    if (elTotal) elTotal.textContent = total.toFixed(2) + ' грн';
}

// Ініціалізація при завантаженні сторінки
document.addEventListener('DOMContentLoaded', function() {
    updateCartCount();
    renderCart();
});
