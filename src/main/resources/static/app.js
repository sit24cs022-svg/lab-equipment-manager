const equipmentBody = document.querySelector("#equipment-body");
const checkoutBody = document.querySelector("#checkout-body");
const equipmentSelect = document.querySelector("#equipment-select");
const toast = document.querySelector("#toast");
let equipment = [];
let checkouts = [];
let toastTimer;

document.querySelector("#today").textContent =
  new Intl.DateTimeFormat(undefined, { weekday: "long", month: "long", day: "numeric" }).format(new Date());

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, function (character) {
    return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[character];
  });
}

async function api(path, options) {
  options = options || {};
  const response = await fetch(path, {
    ...options,
    headers: { "Content-Type": "application/json", ...(options.headers || {}) }
  });
  const data = response.status === 204 ? null : await response.json().catch(function () { return null; });
  if (!response.ok) {
    throw new Error(data && (data.detail || data.message || data.title) || "Request failed. Check the server and try again.");
  }
  return data;
}

function showToast(message, isError) {
  toast.textContent = message;
  toast.classList.toggle("error", Boolean(isError));
  toast.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(function () { toast.classList.remove("show"); }, 3200);
}

function iconFor(category) {
  const lower = category.toLowerCase();
  if (lower.includes("safety")) return "◈";
  if (lower.includes("mechan")) return "⚙";
  if (lower.includes("computer") || lower.includes("elect")) return "⌁";
  return "▣";
}

function renderEquipment() {
  const query = document.querySelector("#search").value.trim().toLowerCase();
  const filtered = equipment.filter(function (item) {
    return [item.name, item.category, item.location].some(function (value) {
      return value.toLowerCase().includes(query);
    });
  });

  equipmentBody.innerHTML = filtered.map(function (item) {
    return '<tr><td><div class="item-cell"><span class="item-icon">' + iconFor(escapeHtml(item.category)) +
      '</span><span>' + escapeHtml(item.name) + '<small class="item-category">' + escapeHtml(item.category) +
      '</small></span></div></td><td>' + escapeHtml(item.location) +
      '</td><td><span class="quantity ' + (item.availableQuantity === 0 ? "none" : "") + '">' +
      item.availableQuantity + " / " + item.totalQuantity +
      '</span></td><td><button class="small-action" data-borrow="' + item.id + '"' +
      (item.availableQuantity < 1 ? " disabled" : "") + '>Borrow</button></td></tr>';
  }).join("");

  document.querySelector("#empty-inventory").classList.toggle("hidden", filtered.length > 0);
  equipmentSelect.innerHTML = '<option value="">Select equipment</option>' + equipment.map(function (item) {
    return '<option value="' + item.id + '"' + (item.availableQuantity < 1 ? " disabled" : "") + ">" +
      escapeHtml(item.name) + " (" + item.availableQuantity + " available)</option>";
  }).join("");
}

function renderCheckouts() {
  const active = checkouts.filter(function (item) { return !item.returnedOn; });
  document.querySelector("#item-types").textContent = equipment.length;
  document.querySelector("#ready-count").textContent = equipment.reduce(function (sum, item) {
    return sum + item.availableQuantity;
  }, 0);
  document.querySelector("#loan-count").textContent = active.length;
  document.querySelector("#empty-checkouts").classList.toggle("hidden", checkouts.length > 0);

  const today = new Date().toISOString().slice(0, 10);
  checkoutBody.innerHTML = checkouts.map(function (item) {
    const returned = Boolean(item.returnedOn);
    const overdue = !returned && item.dueDate < today;
    const status = returned ? "Returned" : overdue ? "Overdue" : "On loan";
    const statusClass = returned ? "returned" : overdue ? "overdue" : "";
    const action = returned ? "" : '<button class="return-action" data-return="' + item.id + '">Mark returned</button>';
    return "<tr><td><strong>" + escapeHtml(item.equipmentName) + "</strong></td><td>" +
      escapeHtml(item.borrowerName) + "</td><td>" + escapeHtml(item.checkedOutOn) + "</td><td>" +
      escapeHtml(item.dueDate) + '</td><td><span class="status ' + statusClass + '">' + status +
      "</span></td><td>" + action + "</td></tr>";
  }).join("");
}

async function refresh() {
  const results = await Promise.all([api("/api/equipment"), api("/api/checkouts")]);
  equipment = results[0];
  checkouts = results[1];
  renderEquipment();
  renderCheckouts();
}

document.querySelector("#search").addEventListener("input", renderEquipment);

equipmentBody.addEventListener("click", function (event) {
  const button = event.target.closest("[data-borrow]");
  if (!button) return;
  equipmentSelect.value = button.dataset.borrow;
  document.querySelector("#borrower-name").focus();
});

document.querySelector("#checkout-form").addEventListener("submit", async function (event) {
  event.preventDefault();
  try {
    await api("/api/checkouts", {
      method: "POST",
      body: JSON.stringify({
        equipmentId: Number(equipmentSelect.value),
        borrowerName: document.querySelector("#borrower-name").value.trim(),
        dueDate: document.querySelector("#due-date").value
      })
    });
    event.target.reset();
    setDefaultDueDate();
    await refresh();
    showToast("Checkout recorded.");
  } catch (error) { showToast(error.message, true); }
});

document.querySelector("#equipment-form").addEventListener("submit", async function (event) {
  event.preventDefault();
  try {
    await api("/api/equipment", {
      method: "POST",
      body: JSON.stringify({
        name: document.querySelector("#item-name").value.trim(),
        category: document.querySelector("#item-category").value.trim(),
        location: document.querySelector("#item-location").value.trim(),
        quantity: Number(document.querySelector("#item-quantity").value)
      })
    });
    event.target.reset();
    document.querySelector("#item-quantity").value = 1;
    await refresh();
    showToast("Equipment added to inventory.");
  } catch (error) { showToast(error.message, true); }
});

checkoutBody.addEventListener("click", async function (event) {
  const button = event.target.closest("[data-return]");
  if (!button) return;
  try {
    await api("/api/checkouts/" + button.dataset.return + "/return", { method: "PUT" });
    await refresh();
    showToast("Return recorded.");
  } catch (error) { showToast(error.message, true); }
});

function setDefaultDueDate() {
  const due = new Date();
  due.setDate(due.getDate() + 7);
  document.querySelector("#due-date").value = due.toISOString().slice(0, 10);
}

setDefaultDueDate();
refresh().catch(function () { showToast("Could not load data. Start the Spring Boot app first.", true); });
