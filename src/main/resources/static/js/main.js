// DriveEase — Main JS

function toggleSidebar() {
  document.querySelector('.sidebar')?.classList.toggle('open');
}

document.addEventListener('click', function(e) {
  const trigger = e.target.closest('[data-dropdown]');
  if (trigger) {
    const menu = document.getElementById(trigger.getAttribute('data-dropdown'));
    if (menu) { menu.classList.toggle('show'); e.stopPropagation(); }
    return;
  }
  document.querySelectorAll('.dropdown-menu.show').forEach(m => m.classList.remove('show'));
});

document.querySelectorAll('.alert[data-auto-dismiss]').forEach(el => {
  setTimeout(() => {
    el.style.transition = 'opacity 0.5s'; el.style.opacity = '0';
    setTimeout(() => el.remove(), 500);
  }, 4000);
});

function initPriceCalculator() {
  const pickupInput  = document.getElementById('pickupDate');
  const returnInput  = document.getElementById('returnDate');
  const dailyRate    = parseFloat(document.getElementById('dailyRateData')?.value || 0);
  const memberDisc   = parseFloat(document.getElementById('memberDiscData')?.value || 0);
  if (!pickupInput || !returnInput || !dailyRate) return;

  function recalculate() {
    const pickup = new Date(pickupInput.value);
    const ret    = new Date(returnInput.value);
    if (!pickupInput.value || !returnInput.value || ret <= pickup) return;
    const days = Math.max(1, Math.ceil((ret - pickup) / 86400000));
    const base = days * dailyRate;
    const disc = base * memberDisc;
    const sub  = base - disc;
    const tax  = sub * 0.17;
    const total = sub + tax;
    const set = (id, val) => { const el = document.getElementById(id); if (el) el.textContent = val; };
    set('totalDaysDisplay',  days + ' day' + (days > 1 ? 's' : ''));
    set('baseAmountDisplay', 'PKR ' + base.toFixed(2));
    set('discountDisplay',   '- PKR ' + disc.toFixed(2));
    set('taxDisplay',        'PKR ' + tax.toFixed(2));
    set('totalAmountDisplay','PKR ' + total.toFixed(2));
  }
  pickupInput.addEventListener('change', recalculate);
  returnInput.addEventListener('change', recalculate);
  recalculate();
}

document.querySelectorAll('[data-confirm]').forEach(el => {
  el.addEventListener('click', function(e) {
    if (!confirm(this.getAttribute('data-confirm'))) e.preventDefault();
  });
});

const pickupEl = document.getElementById('pickupDate');
const returnEl = document.getElementById('returnDate');
if (pickupEl && returnEl) {
  pickupEl.min = new Date().toISOString().split('T')[0];
  pickupEl.addEventListener('change', () => {
    returnEl.min = pickupEl.value;
    if (returnEl.value && returnEl.value <= pickupEl.value) {
      const d = new Date(pickupEl.value); d.setDate(d.getDate() + 1);
      returnEl.value = d.toISOString().split('T')[0];
    }
  });
}

const heroPickup = document.getElementById('heroPickup');
const heroReturn = document.getElementById('heroReturn');
if (heroPickup) {
  const today = new Date().toISOString().split('T')[0];
  heroPickup.min = heroPickup.value = today;
  const tomorrow = new Date(); tomorrow.setDate(tomorrow.getDate() + 1);
  heroReturn.min = heroReturn.value = tomorrow.toISOString().split('T')[0];
}

function showToast(message, type = 'success') {
  let container = document.querySelector('.toast-container');
  if (!container) { container = document.createElement('div'); container.className = 'toast-container'; document.body.appendChild(container); }
  const toast = document.createElement('div');
  toast.className = 'toast ' + type;
  const icon = type === 'success' ? 'check-circle' : type === 'error' ? 'x-circle' : 'info-circle';
  toast.innerHTML = '<i class="bi bi-' + icon + '"></i> ' + message;
  container.appendChild(toast);
  toast.addEventListener('click', () => toast.remove());
  setTimeout(() => { toast.style.transition = 'opacity 0.4s'; toast.style.opacity = '0'; setTimeout(() => toast.remove(), 400); }, 3500);
}

const path = window.location.pathname;
document.querySelectorAll('.sidebar-link').forEach(link => {
  const href = link.getAttribute('href');
  if (href && (href === path || (path.startsWith(href) && href.length > 1))) link.classList.add('active');
});

document.addEventListener('DOMContentLoaded', initPriceCalculator);
