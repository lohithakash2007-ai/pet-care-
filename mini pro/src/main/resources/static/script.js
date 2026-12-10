const STORAGE_KEY = "pawcare-browser-data-v1";
const COLLECTIONS = ["pets", "feeding", "appointments", "reminders", "medical", "health", "grooming", "inventory", "expenses", "checklist"];
const TODAY = () => localDate(new Date());
const state = {};
let toastTimer;
let activePetId = null;

function localDate(date) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}
function offsetDate(days) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  return localDate(date);
}
function dateTimeOffset(days, hour = 9, minute = 0) {
  const date = new Date();
  date.setDate(date.getDate() + days);
  date.setHours(hour, minute, 0, 0);
  return `${localDate(date)}T${String(hour).padStart(2, "0")}:${String(minute).padStart(2, "0")}`;
}
function monthOffset(months) {
  const date = new Date();
  date.setDate(1);
  date.setMonth(date.getMonth() + months);
  return localDate(date);
}
function sampleData() {
  const pets = [
    { id: "demo-pet-milo", name: "Milo", animal_type: "Dog", breed: "Golden Retriever", gender: "Male", date_of_birth: "2021-04-12", weight: 28.4, adoption_date: "2021-07-02", photo_url: "https://images.unsplash.com/photo-1552053831-71594a27632d?auto=format&fit=crop&w=800&q=80", special_notes: "Enjoys long walks and chicken treats.", source: "demo" },
    { id: "demo-pet-luna", name: "Luna", animal_type: "Cat", breed: "Domestic Shorthair", gender: "Female", date_of_birth: "2022-09-20", weight: 4.6, adoption_date: "2023-01-15", photo_url: "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=800&q=80", special_notes: "Indoor cat; prefers quiet spaces.", source: "demo" },
    { id: "demo-pet-pepper", name: "Pepper", animal_type: "Rabbit", breed: "Mini Lop", gender: "Female", date_of_birth: "2023-02-08", weight: 2.1, adoption_date: "2023-05-10", photo_url: "https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?auto=format&fit=crop&w=800&q=80", special_notes: "Needs daily hay and supervised exercise.", source: "demo" }
  ];
  const record = (values) => ({ ...values, source: "demo" });
  const health = [
    record({ id: "demo-health-milo-old", pet_id: pets[0].id, record_date: offsetDate(-90), weight: 27.1, checkup_date: offsetDate(-90), allergies: "None known", previous_treatment: "Routine wellness check", medication: "", veterinarian: "Dr. Asha Rao", veterinary_notes: "Healthy coat and energy." }),
    record({ id: "demo-health-milo-new", pet_id: pets[0].id, record_date: offsetDate(-18), weight: 28.4, checkup_date: offsetDate(-18), allergies: "None known", previous_treatment: "", medication: "", veterinarian: "Dr. Asha Rao", veterinary_notes: "Weight stable." }),
    record({ id: "demo-health-luna-old", pet_id: pets[1].id, record_date: offsetDate(-70), weight: 4.4, checkup_date: offsetDate(-70), allergies: "Sensitive to some fish-based foods", previous_treatment: "", medication: "", veterinarian: "Dr. Neel Shah", veterinary_notes: "Monitor diet." }),
    record({ id: "demo-health-luna-new", pet_id: pets[1].id, record_date: offsetDate(-12), weight: 4.6, checkup_date: offsetDate(-12), allergies: "Sensitive to some fish-based foods", previous_treatment: "", medication: "", veterinarian: "Dr. Neel Shah", veterinary_notes: "Good progress." }),
    record({ id: "demo-health-pepper-old", pet_id: pets[2].id, record_date: offsetDate(-60), weight: 1.9, checkup_date: offsetDate(-60), allergies: "", previous_treatment: "", medication: "", veterinarian: "Dr. Asha Rao", veterinary_notes: "Healthy growth." }),
    record({ id: "demo-health-pepper-new", pet_id: pets[2].id, record_date: offsetDate(-8), weight: 2.1, checkup_date: offsetDate(-8), allergies: "", previous_treatment: "", medication: "", veterinarian: "Dr. Asha Rao", veterinary_notes: "Continue current hay-based diet." })
  ];
  return {
    version: 1,
    pets,
    feeding: [
      record({ id: "demo-feed-milo", pet_id: pets[0].id, food_name: "Adult chicken kibble", quantity: "180 g", meal_type: "Breakfast", feeding_time: "08:00", schedule_date: TODAY(), status: "PENDING" }),
      record({ id: "demo-feed-luna", pet_id: pets[1].id, food_name: "Indoor cat formula", quantity: "65 g", meal_type: "Breakfast", feeding_time: "08:30", schedule_date: TODAY(), status: "COMPLETED" }),
      record({ id: "demo-feed-pepper", pet_id: pets[2].id, food_name: "Timothy hay and greens", quantity: "1 bowl", meal_type: "Dinner", feeding_time: "18:00", schedule_date: TODAY(), status: "PENDING" }),
      record({ id: "demo-feed-next", pet_id: pets[0].id, food_name: "Adult chicken kibble", quantity: "180 g", meal_type: "Breakfast", feeding_time: "08:00", schedule_date: offsetDate(1), status: "PENDING" })
    ],
    appointments: [
      record({ id: "demo-appt-milo", pet_id: pets[0].id, vet_name: "Dr. Asha Rao", clinic_name: "Green Paws Veterinary Clinic", contact_info: "080-555-0142", appointment_at: dateTimeOffset(5, 10, 30), reason: "Annual wellness exam and booster review", status: "SCHEDULED" }),
      record({ id: "demo-appt-luna", pet_id: pets[1].id, vet_name: "Dr. Neel Shah", clinic_name: "Whiskers Animal Care", contact_info: "080-555-0188", appointment_at: dateTimeOffset(16, 14), reason: "Routine dental check", status: "SCHEDULED" })
    ],
    reminders: [
      record({ id: "demo-reminder-overdue", pet_id: pets[0].id, title: "Refill flea prevention", category: "Medication", priority: "HIGH", scheduled_at: dateTimeOffset(-2, 9), description: "Check the vet's recommended dose.", completed: false }),
      record({ id: "demo-reminder-luna", pet_id: pets[1].id, title: "Give daily supplement", category: "Medication", priority: "MEDIUM", scheduled_at: dateTimeOffset(1, 8), description: "Mix into breakfast.", completed: false }),
      record({ id: "demo-reminder-vaccine", pet_id: pets[2].id, title: "Review vaccination schedule", category: "Vaccination", priority: "LOW", scheduled_at: dateTimeOffset(9, 11), description: "Confirm the next due date with the clinic.", completed: false })
    ],
    medical: [
      record({ id: "demo-med-milo", pet_id: pets[0].id, record_type: "Vaccination", record_date: offsetDate(-100), title: "Annual vaccination", description: "Core booster administered.", medication: "Core booster", veterinarian: "Dr. Asha Rao", clinic_name: "Green Paws Veterinary Clinic", notes: "Next review in one year." }),
      record({ id: "demo-med-luna", pet_id: pets[1].id, record_type: "Allergy", record_date: offsetDate(-45), title: "Food sensitivity noted", description: "Avoid fish-based treats.", medication: "", veterinarian: "Dr. Neel Shah", clinic_name: "Whiskers Animal Care", notes: "No medication required." }),
      record({ id: "demo-med-pepper", pet_id: pets[2].id, record_type: "Checkup", record_date: offsetDate(-8), title: "Routine wellness check", description: "Healthy appetite and teeth.", medication: "", veterinarian: "Dr. Asha Rao", clinic_name: "Green Paws Veterinary Clinic", notes: "Continue regular hay intake." })
    ],
    health,
    grooming: [
      record({ id: "demo-groom-milo", pet_id: pets[0].id, service_type: "Bath and brush", scheduled_at: dateTimeOffset(8, 11), status: "SCHEDULED", notes: "Use gentle shampoo." }),
      record({ id: "demo-groom-luna", pet_id: pets[1].id, service_type: "Nail trimming", scheduled_at: dateTimeOffset(-10, 15), status: "COMPLETED", notes: "Handled calmly with breaks." })
    ],
    inventory: [
      record({ id: "demo-food-kibble", food_name: "Adult chicken kibble", brand: "Happy Tails", food_category: "Dry food", quantity: 1.2, unit: "kg", minimum_stock_threshold: 2, expiry_date: offsetDate(100) }),
      record({ id: "demo-food-hay", food_name: "Timothy hay", brand: "Meadow Fresh", food_category: "Hay", quantity: 4, unit: "kg", minimum_stock_threshold: 1, expiry_date: offsetDate(160) }),
      record({ id: "demo-food-treats", food_name: "Salmon bites", brand: "Whiskers Choice", food_category: "Treats", quantity: 3, unit: "pack", minimum_stock_threshold: 1, expiry_date: offsetDate(25) })
    ],
    expenses: [
      record({ id: "demo-expense-food", pet_id: pets[0].id, category: "Food", amount: 1850, expense_date: offsetDate(-4), description: "Monthly kibble and hay restock" }),
      record({ id: "demo-expense-vet", pet_id: pets[0].id, category: "Veterinary", amount: 1200, expense_date: offsetDate(-15), description: "Routine wellness visit" }),
      record({ id: "demo-expense-groom", pet_id: pets[1].id, category: "Grooming", amount: 650, expense_date: monthOffset(-1), description: "Nail trim and coat care" }),
      record({ id: "demo-expense-med", pet_id: pets[1].id, category: "Medication", amount: 420, expense_date: monthOffset(-2), description: "Daily supplement" })
    ],
    checklist: [
      record({ id: "demo-task-milo", pet_id: pets[0].id, task_name: "Morning walk", task_date: TODAY(), category: "Exercise", completed: false }),
      record({ id: "demo-task-luna", pet_id: pets[1].id, task_name: "Refresh water bowl", task_date: TODAY(), category: "Daily care", completed: true }),
      record({ id: "demo-task-pepper", pet_id: pets[2].id, task_name: "Serve fresh greens", task_date: TODAY(), category: "Feeding", completed: false }),
      record({ id: "demo-task-next", pet_id: pets[0].id, task_name: "Evening walk", task_date: offsetDate(1), category: "Exercise", completed: false })
    ]
  };
}

const forms = {
  pet: { collection: "pets", title: "Add a pet", fields: [
    ["name", "Pet name", "text", true], ["animal_type", "Animal type", "select", true, ["Dog", "Cat", "Rabbit", "Bird", "Other"]],
    ["breed", "Breed", "text"], ["gender", "Gender", "select", false, ["Female", "Male", "Unknown"]],
    ["date_of_birth", "Date of birth", "date"], ["weight", "Weight (kg)", "number"],
    ["adoption_date", "Adoption date", "date"], ["photo_url", "Photo URL", "url"],
    ["special_notes", "Special notes", "textarea"]
  ] },
  feeding: { collection: "feeding", title: "Schedule feeding", fields: [
    ["pet_id", "Pet", "pet", true], ["food_name", "Food name", "text", true], ["quantity", "Quantity", "text", true],
    ["meal_type", "Meal type", "select", true, ["Breakfast", "Lunch", "Dinner", "Snack"]],
    ["feeding_time", "Feeding time", "time", true], ["schedule_date", "Date", "date", true],
    ["status", "Status", "select", true, ["PENDING", "COMPLETED", "MISSED"]]
  ] },
  appointments: { collection: "appointments", title: "Book appointment", fields: [
    ["pet_id", "Pet", "pet", true], ["vet_name", "Veterinarian", "text", true], ["clinic_name", "Clinic", "text", true],
    ["contact_info", "Contact information", "text"], ["appointment_at", "Date and time", "datetime-local", true],
    ["reason", "Reason", "textarea", true], ["status", "Status", "select", true, ["SCHEDULED", "COMPLETED", "CANCELLED"]]
  ] },
  reminder: { collection: "reminders", title: "Create reminder", fields: [
    ["pet_id", "Pet", "pet"], ["title", "Reminder", "text", true],
    ["category", "Category", "select", true, ["Feeding", "Medication", "Vaccination", "Grooming", "Veterinary checkup"]],
    ["priority", "Priority", "select", true, ["Low", "Normal", "High", "Urgent"]],
    ["scheduled_at", "Date and time", "datetime-local", true], ["description", "Details", "textarea"]
  ] },
  medical: { collection: "medical", title: "Add medical record", fields: [
    ["pet_id", "Pet", "pet", true], ["record_type", "Record type", "select", true, ["Vaccination", "Checkup", "Allergy", "Treatment", "Medication"]],
    ["record_date", "Date", "date", true], ["title", "Title", "text", true], ["description", "Description", "textarea"],
    ["medication", "Medication", "text"], ["veterinarian", "Veterinarian", "text"], ["clinic_name", "Clinic", "text"], ["notes", "Notes", "textarea"]
  ] },
  health: { collection: "health", title: "Add health record", fields: [
    ["pet_id", "Pet", "pet", true], ["record_date", "Record date", "date", true], ["weight", "Weight (kg)", "number"],
    ["checkup_date", "Health checkup date", "date"], ["allergies", "Allergies", "textarea"],
    ["previous_treatment", "Previous treatments", "textarea"], ["medication", "Medication", "textarea"],
    ["veterinarian", "Veterinarian", "text"], ["veterinary_notes", "Veterinary notes", "textarea"]
  ] },
  grooming: { collection: "grooming", title: "Schedule grooming", fields: [
    ["pet_id", "Pet", "pet", true], ["service_type", "Grooming service", "select", true, ["Bath and brush", "Full grooming", "Nail trimming", "Fur trimming", "Ear cleaning", "Other"]],
    ["scheduled_at", "Date and time", "datetime-local", true], ["status", "Status", "select", true, ["SCHEDULED", "COMPLETED", "CANCELLED"]],
    ["notes", "Notes", "textarea"]
  ] },
  inventory: { collection: "inventory", title: "Add food inventory", fields: [
    ["food_name", "Food name", "text", true], ["brand", "Brand", "text"], ["food_category", "Category", "text", true],
    ["quantity", "Quantity in stock", "number", true], ["unit", "Unit", "select", true, ["kg", "g", "pack", "can", "L"]],
    ["minimum_stock_threshold", "Minimum stock level", "number", true], ["expiry_date", "Expiry date", "date"]
  ] },
  expenses: { collection: "expenses", title: "Add expense", fields: [
    ["pet_id", "Pet", "pet"], ["category", "Category", "select", true, ["Food", "Veterinary", "Grooming", "Medication", "Others"]],
    ["amount", "Amount (₹)", "number", true], ["expense_date", "Date", "date", true], ["description", "Description", "textarea", true]
  ] },
  checklist: { collection: "checklist", title: "Add care task", fields: [
    ["pet_id", "Pet", "pet", true], ["task_name", "Task", "text", true],
    ["category", "Category", "select", true, ["Feeding", "Medication", "Exercise", "Grooming", "Daily care", "Other"]],
    ["task_date", "Date", "date", true]
  ] }
};

function esc(value) {
  return String(value ?? "").replace(/[&<>"']/g, (char) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[char]));
}
function hasValidStore(value) {
  return value && value.version === 1 && COLLECTIONS.every((key) =>
    Array.isArray(value[key]) && value[key].every((item) =>
      item && typeof item === "object" && !Array.isArray(item) &&
      (typeof item.id === "string" || typeof item.id === "number") && String(item.id).length > 0 &&
      Object.values(forms).find((config) => config.collection === key).fields.every((field) => {
        const [name, , type, required] = field;
        const value = item[name];
        if (value === undefined || value === null || value === "") return !required;
        if (type === "number") return typeof value === "number" && Number.isFinite(value);
        if (type === "pet") return typeof value === "string" || typeof value === "number";
        return typeof value === "string" && (!required || value.trim() !== "");
      }) &&
      (!["reminders", "checklist"].includes(key) || typeof item.completed === "boolean")
    )
  );
}
function saveStore(next) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
  } catch (error) {
    throw new Error("Could not save your changes in this browser. Check local storage availability and space.");
  }
  Object.keys(state).forEach((key) => delete state[key]);
  Object.assign(state, next);
}
function initializeStore() {
  let stored;
  try {
    stored = localStorage.getItem(STORAGE_KEY);
  } catch (error) {
    Object.assign(state, sampleData());
    toast("Browser storage is unavailable. Changes may not persist.");
    return;
  }
  if (stored === null) {
    try {
      saveStore(sampleData());
    } catch (error) {
      Object.assign(state, sampleData());
      toast(error.message);
    }
    return;
  }
  try {
    const parsed = JSON.parse(stored);
    if (!hasValidStore(parsed)) throw new Error("Invalid PawCare data");
    state.version = 1;
    COLLECTIONS.forEach((key) => { state[key] = parsed[key]; });
  } catch (error) {
    try {
      saveStore(sampleData());
      toast("Saved data was unreadable. The demo records have been restored.");
    } catch (saveError) {
      Object.assign(state, sampleData());
      toast(saveError.message);
    }
  }
}
function petName(id) {
  const pet = state.pets.find((item) => String(item.id) === String(id));
  return pet ? pet.name : "Pet removed";
}
function isDemo(record) {
  return record.source === "demo";
}
function recordBadge(record) {
  return `<span class="source-badge ${isDemo(record) ? "sample" : "user"}">${isDemo(record) ? "Demo sample" : "Your record"}</span>`;
}
function formatDate(value, withTime = false) {
  if (!value) return "";
  const date = new Date(value.length === 10 ? `${value}T12:00:00` : value);
  if (Number.isNaN(date.getTime())) return value;
  return new Intl.DateTimeFormat("en-IN", withTime
    ? { day: "numeric", month: "short", year: "numeric", hour: "numeric", minute: "2-digit" }
    : { day: "numeric", month: "short", year: "numeric" }).format(date);
}
function formatMoney(value) {
  return `₹${Number(value || 0).toLocaleString("en-IN", { maximumFractionDigits: 2 })}`;
}
function toast(message) {
  const element = document.getElementById("toast");
  if (!element) return;
  element.textContent = message;
  element.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => element.classList.remove("show"), 3000);
}
function refreshIcons() {
  if (window.lucide && typeof window.lucide.createIcons === "function") window.lucide.createIcons();
}

function bindNavigation() {
  document.querySelectorAll(".nav-item").forEach((button) => button.addEventListener("click", () => {
    document.querySelectorAll(".nav-item").forEach((item) => item.classList.toggle("active", item === button));
    document.querySelectorAll(".page").forEach((page) => page.classList.toggle("active", page.id === button.dataset.page));
    document.querySelector(".sidebar").classList.remove("open");
    if (button.dataset.page === "expenses" || button.dataset.page === "dashboard") requestAnimationFrame(drawCharts);
    refreshIcons();
  }));
  document.getElementById("menuBtn").addEventListener("click", () => document.querySelector(".sidebar").classList.toggle("open"));
  document.getElementById("notificationBtn").addEventListener("click", () => {
    document.querySelector('.nav-item[data-page="reminders"]').click();
  });
  document.getElementById("petSearch").addEventListener("input", renderPets);
  document.getElementById("petTypeFilter").addEventListener("change", renderPets);
  document.getElementById("checklistFilter").addEventListener("change", renderChecklist);
  document.getElementById("resetDemoBtn").addEventListener("click", resetDemoData);
  document.getElementById("modal").addEventListener("click", (event) => {
    if (event.target.id === "modal") closeModal();
  });
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") closeModal();
  });
  document.addEventListener("click", handleAction);
  document.addEventListener("change", (event) => {
    const checkbox = event.target.closest("[data-checklist-id]");
    if (checkbox) setChecklistComplete(checkbox.dataset.checklistId, checkbox.checked);
  });
  document.getElementById("chatForm").addEventListener("submit", respondToAssistant);
  window.addEventListener("resize", () => requestAnimationFrame(drawCharts));
}

function renderAll() {
  renderPetFilterOptions();
  renderPets();
  renderCollection("feeding");
  renderTodayFeedings();
  renderCollection("appointments");
  renderReminders();
  renderCollection("medical");
  renderCollection("health");
  renderCollection("grooming");
  renderCollection("inventory");
  renderCollection("expenses");
  renderChecklist();
  renderDashboard();
  refreshIcons();
  requestAnimationFrame(drawCharts);
}
function renderPetFilterOptions() {
  const filter = document.getElementById("petTypeFilter");
  const selected = filter.value;
  const types = [...new Set(state.pets.map((pet) => pet.animal_type).filter(Boolean))].sort();
  filter.innerHTML = `<option value="">All animal types</option>${types.map((type) => `<option value="${esc(type)}">${esc(type)}</option>`).join("")}`;
  filter.value = types.includes(selected) ? selected : "";
}
function renderPets() {
  const search = document.getElementById("petSearch").value.trim().toLowerCase();
  const type = document.getElementById("petTypeFilter").value;
  const pets = state.pets.filter((pet) => String(pet.name || "").toLowerCase().includes(search) && (!type || pet.animal_type === type));
  const grid = document.getElementById("petGrid");
  grid.innerHTML = pets.length ? pets.map((pet) => {
    const image = safeImageUrl(pet.photo_url);
    return `<article class="pet-card">
      <div class="pet-photo">${image ? `<img src="${esc(image)}" alt="${esc(pet.name)}">` : '<i data-lucide="paw-print"></i>'}</div>
      <div class="pet-card-body"><div class="pet-title-row"><h3>${esc(pet.name)}</h3>${recordBadge(pet)}</div>
        <span class="muted">${esc(pet.animal_type)} · ${esc(pet.breed || "Breed not set")}</span>
        <div class="row-actions">
          <button class="secondary compact" type="button" data-action="profile" data-id="${esc(pet.id)}">View profile</button>
          <button class="icon-action" type="button" data-action="edit" data-kind="pet" data-id="${esc(pet.id)}" aria-label="Edit ${esc(pet.name)}"><i data-lucide="pencil"></i></button>
          <button class="icon-action" type="button" data-action="delete" data-kind="pets" data-id="${esc(pet.id)}" aria-label="Delete ${esc(pet.name)}"><i data-lucide="trash-2"></i></button>
        </div>
      </div>
    </article>`;
  }).join("") : `<div class="empty">${state.pets.length ? "No pets match your search." : "No pets yet. Add your first pet to get started."}</div>`;
  refreshIcons();
}
function safeImageUrl(value) {
  if (!value) return "";
  try {
    const url = new URL(value, window.location.href);
    return ["http:", "https:"].includes(url.protocol) ? url.href : "";
  } catch (error) {
    return "";
  }
}

function renderCollection(kind) {
  const config = forms[kind];
  const targetId = ({ appointments: "appointmentList", expenses: "expenseList" })[kind] || `${kind}List`;
  const target = document.getElementById(targetId);
  if (!target) return;
  const rows = [...state[config.collection]].sort((a, b) => recordDate(b, kind).localeCompare(recordDate(a, kind)));
  target.innerHTML = rows.length ? rows.map((row) => renderRow(kind, row)).join("") : `<div class="empty">No ${esc(collectionNoun(kind))} yet.</div>`;
}
function collectionNoun(kind) {
  return ({ feeding: "feeding schedules", appointments: "appointments", medical: "medical records", health: "health records", grooming: "grooming sessions", inventory: "food products", expenses: "expenses" })[kind] || "records";
}
function recordDate(row, kind) {
  return row.appointment_at || row.scheduled_at || row.record_date || row.expense_date || row.schedule_date || row.task_date || row.expiry_date || "";
}
function titleFor(kind, row) {
  return ({
    feeding: `${row.meal_type || "Meal"} · ${row.food_name || "Feeding"}`,
    appointments: row.reason || "Veterinary appointment",
    reminder: row.title || "Reminder",
    medical: row.title || row.record_type || "Medical record",
    health: `Health check · ${petName(row.pet_id)}`,
    grooming: row.service_type || "Grooming session",
    inventory: row.food_name || "Food item",
    expenses: row.description || row.category || "Expense"
  })[kind] || "Record";
}
function displayField(name, value) {
  if (value === undefined || value === null || value === "") return "";
  if (name === "pet_id") return petName(value);
  if (name.endsWith("_at")) return formatDate(String(value), true);
  if (["record_date", "checkup_date", "date_of_birth", "adoption_date", "schedule_date", "task_date", "expense_date", "expiry_date"].includes(name)) return formatDate(String(value));
  if (name === "amount") return formatMoney(value);
  if (name === "completed") return value ? "Completed" : "Pending";
  if (name === "weight") return `${value} kg`;
  if (name === "minimum_stock_threshold") return `${value}`;
  return String(value);
}
function rowDetails(kind, row) {
  return forms[kind].fields
    .filter(([name]) => !["title", "name"].includes(name))
    .map(([name, label]) => {
      const value = displayField(name, row[name]);
      return value ? `<span><b>${esc(label)}:</b> ${esc(value)}</span>` : "";
    })
    .filter(Boolean).join("");
}
function rowActions(kind, row) {
  let statusActions = "";
  if (kind === "feeding" && row.status !== "COMPLETED") statusActions += `<button class="icon-action" type="button" data-action="status" data-kind="${kind}" data-status="COMPLETED" data-id="${esc(row.id)}" aria-label="Mark feeding complete"><i data-lucide="check"></i></button>`;
  if (kind === "reminder" && !row.completed) statusActions += `<button class="icon-action" type="button" data-action="complete-reminder" data-id="${esc(row.id)}" aria-label="Complete reminder"><i data-lucide="check"></i></button>`;
  if (kind === "checklist" && !row.completed) statusActions += `<button class="icon-action" type="button" data-action="complete-task" data-id="${esc(row.id)}" aria-label="Complete task"><i data-lucide="check"></i></button>`;
  if (["appointments", "grooming"].includes(kind) && row.status === "SCHEDULED") {
    statusActions += `<button class="icon-action" type="button" data-action="status" data-kind="${kind}" data-status="COMPLETED" data-id="${esc(row.id)}" aria-label="Mark completed"><i data-lucide="check"></i></button>`;
    statusActions += `<button class="icon-action" type="button" data-action="status" data-kind="${kind}" data-status="CANCELLED" data-id="${esc(row.id)}" aria-label="Cancel"><i data-lucide="ban"></i></button>`;
  }
  return `${statusActions}<button class="icon-action" type="button" data-action="edit" data-kind="${kind}" data-id="${esc(row.id)}" aria-label="Edit record"><i data-lucide="pencil"></i></button><button class="icon-action" type="button" data-action="delete" data-kind="${forms[kind].collection}" data-id="${esc(row.id)}" aria-label="Delete record"><i data-lucide="trash-2"></i></button>`;
}
function renderRow(kind, row, options = {}) {
  const overdue = kind === "reminder" && !row.completed && new Date(row.scheduled_at) < new Date();
  const statusText = kind === "reminder" ? (row.completed ? "COMPLETED" : row.priority) : row.status;
  const badgeClass = overdue ? "overdue" : (["COMPLETED", "CANCELLED"].includes(statusText) ? "status-done" : "");
  const status = statusText ? `<span class="badge ${badgeClass}">${overdue ? "OVERDUE · " : ""}${esc(statusText)}</span>` : "";
  const details = rowDetails(kind, row);
  const info = [kind === "health" || kind === "medical" || kind === "expenses" || kind === "inventory" ? "" : petName(row.pet_id), details].filter(Boolean).join(" · ");
  return `<article class="list-row ${overdue ? "row-overdue" : ""}">
    <div class="list-main"><strong>${esc(titleFor(kind, row))} ${status}</strong>
      <div class="row-subline">${recordBadge(row)}${info ? `<span class="muted">${info}</span>` : ""}</div>
      ${options.showDetails === false ? "" : `<div class="record-details">${details}</div>`}
    </div><div class="row-actions">${rowActions(kind, row)}</div>
  </article>`;
}

function renderTodayFeedings() {
  const rows = state.feeding.filter((item) => item.schedule_date === TODAY()).sort((a, b) => (a.feeding_time || "").localeCompare(b.feeding_time || ""));
  document.getElementById("todayFeedingList").innerHTML = rows.length ? rows.map((row) => renderRow("feeding", row, { showDetails: false })).join("") : `<div class="empty">No feeding scheduled for today.</div>`;
  refreshIcons();
}
function renderReminders() {
  const target = document.getElementById("reminderList");
  const pending = state.reminders.filter((row) => !row.completed).sort((a, b) => a.scheduled_at.localeCompare(b.scheduled_at));
  const completed = state.reminders.filter((row) => row.completed).sort((a, b) => b.scheduled_at.localeCompare(a.scheduled_at));
  target.innerHTML = `<h2 class="section-title">Pending</h2>${pending.length ? pending.map((row) => renderRow("reminder", row)).join("") : '<div class="empty">No pending reminders.</div>'}
    <h2 class="section-title">Completed</h2>${completed.length ? completed.map((row) => renderRow("reminder", row)).join("") : '<div class="empty">No completed reminders yet.</div>'}`;
  refreshIcons();
}
function renderChecklist() {
  const showAll = document.getElementById("checklistFilter").value === "all";
  const rows = state.checklist.filter((row) => showAll || row.task_date === TODAY()).sort((a, b) => a.task_date.localeCompare(b.task_date));
  document.getElementById("checklistList").innerHTML = rows.length ? rows.map((row) => `
    <article class="check-item ${row.completed ? "done" : ""}">
      <input type="checkbox" data-checklist-id="${esc(row.id)}" aria-label="Mark ${esc(row.task_name)} complete" ${row.completed ? "checked" : ""}>
      <div class="check-main"><strong>${esc(row.task_name)}</strong><span class="muted">${esc(petName(row.pet_id))} · ${esc(row.category || "Care")} · ${esc(formatDate(row.task_date))}</span>${recordBadge(row)}</div>
      <div class="row-actions"><button class="icon-action" type="button" data-action="edit" data-kind="checklist" data-id="${esc(row.id)}" aria-label="Edit task"><i data-lucide="pencil"></i></button><button class="icon-action" type="button" data-action="delete" data-kind="checklist" data-id="${esc(row.id)}" aria-label="Delete task"><i data-lucide="trash-2"></i></button></div>
    </article>`).join("") : `<div class="empty">${showAll ? "No care tasks yet." : "No tasks for today."}</div>`;
  refreshIcons();
}

function renderDashboard() {
  const today = TODAY();
  const now = new Date();
  const month = today.slice(0, 7);
  const todayMeals = state.feeding.filter((row) => row.schedule_date === today);
  const upcomingAppointments = state.appointments.filter((row) => row.status === "SCHEDULED" && new Date(row.appointment_at) >= now);
  const pendingReminders = state.reminders.filter((row) => !row.completed);
  const overdue = pendingReminders.filter((row) => new Date(row.scheduled_at) < now);
  const lowStock = state.inventory.filter((row) => Number(row.quantity) <= Number(row.minimum_stock_threshold));
  const monthTotal = state.expenses.filter((row) => row.expense_date && row.expense_date.slice(0, 7) === month).reduce((sum, row) => sum + Number(row.amount || 0), 0);
  document.getElementById("today").textContent = new Intl.DateTimeFormat("en", { weekday: "long", month: "long", day: "numeric" }).format(now);
  document.getElementById("checkDate").textContent = new Intl.DateTimeFormat("en", { month: "long", day: "numeric", year: "numeric" }).format(now);
  document.getElementById("petsCount").textContent = state.pets.length;
  document.getElementById("feedingCount").textContent = todayMeals.length;
  document.getElementById("apptCount").textContent = upcomingAppointments.length;
  document.getElementById("reminderCount").textContent = pendingReminders.length;
  document.getElementById("expenseTotal").textContent = formatMoney(monthTotal);
  document.getElementById("attentionList").innerHTML = `
    <div class="attention-item"><strong>Overdue reminders</strong><span class="${overdue.length ? "attention-value" : ""}">${overdue.length}</span></div>
    <div class="attention-item"><strong>Low-stock items</strong><span class="${lowStock.length ? "attention-value" : ""}">${lowStock.length}</span></div>
    <div class="attention-item"><strong>This month's expenses</strong><span>${formatMoney(monthTotal)}</span></div>
    <div class="attention-item"><strong>Total expenses</strong><span>${formatMoney(state.expenses.reduce((sum, row) => sum + Number(row.amount || 0), 0))}</span></div>
    ${lowStock.map((item) => `<div class="attention-item low-stock-item"><strong>${esc(item.food_name)}</strong><span>${esc(item.quantity)} ${esc(item.unit || "")} left</span></div>`).join("")}
    ${overdue.map((item) => `<div class="attention-item low-stock-item"><strong>${esc(item.title)}</strong><span>${esc(formatDate(item.scheduled_at, true))}</span></div>`).join("")}`;
  const activities = upcomingActivities(now);
  document.getElementById("scheduleList").innerHTML = activities.length ? activities.slice(0, 6).map((activity) =>
    `<div class="attention-item"><div><strong>${esc(activity.title)}</strong><small class="activity-pet">${esc(activity.pet)}</small></div><span>${esc(activity.when)}</span></div>`
  ).join("") : `<div class="empty">No upcoming activities.</div>`;
  document.getElementById("notificationDot").style.display = overdue.length ? "block" : "none";
  document.getElementById("expensePageTotal").textContent = `${formatMoney(monthTotal)} this month · ${formatMoney(state.expenses.reduce((sum, row) => sum + Number(row.amount || 0), 0))} total`;
}
function upcomingActivities(now) {
  const limit = new Date(now.getTime() + 14 * 24 * 60 * 60 * 1000);
  const values = [];
  state.feeding.forEach((row) => {
    const date = new Date(`${row.schedule_date}T${row.feeding_time || "12:00"}`);
    if (row.status !== "COMPLETED" && date >= now && date <= limit) values.push({ date, title: `${row.meal_type}: ${row.food_name}`, pet: petName(row.pet_id) });
  });
  state.appointments.forEach((row) => {
    const date = new Date(row.appointment_at);
    if (row.status === "SCHEDULED" && date >= now && date <= limit) values.push({ date, title: "Vet appointment", pet: petName(row.pet_id) });
  });
  state.reminders.forEach((row) => {
    const date = new Date(row.scheduled_at);
    if (!row.completed && date >= now && date <= limit) values.push({ date, title: row.title, pet: petName(row.pet_id) });
  });
  state.grooming.forEach((row) => {
    const date = new Date(row.scheduled_at);
    if (row.status === "SCHEDULED" && date >= now && date <= limit) values.push({ date, title: row.service_type, pet: petName(row.pet_id) });
  });
  return values.sort((a, b) => a.date - b.date).map((item) => ({ ...item, when: formatDate(item.date.toISOString(), true) }));
}

function defaultFor(name, type) {
  if (["schedule_date", "task_date", "record_date", "checkup_date", "expense_date"].includes(name)) return TODAY();
  if (name === "feeding_time") return "08:00";
  if (name === "appointment_at" || name === "scheduled_at") return dateTimeOffset(1, 10);
  if (name === "status") return type === "feeding" ? "PENDING" : "SCHEDULED";
  if (name === "priority") return "Normal";
  if (name === "unit") return "kg";
  if (name === "minimum_stock_threshold") return "1";
  return "";
}
function fieldMarkup([name, label, type, required, choices], value, formKind) {
  const current = value === undefined || value === null ? defaultFor(name, formKind) : String(value);
  const requiredAttr = required ? "required" : "";
  let input;
  if (type === "textarea") input = `<textarea name="${esc(name)}" ${requiredAttr}>${esc(current)}</textarea>`;
  else if (type === "pet") {
    const petOptions = state.pets.map((pet) => `<option value="${esc(pet.id)}" ${String(pet.id) === current ? "selected" : ""}>${esc(pet.name)}</option>`).join("");
    input = `<select name="${esc(name)}" ${requiredAttr}><option value="">Select pet</option>${petOptions}</select>`;
  } else if (type === "select") {
    const options = choices.map((choice) => `<option value="${esc(choice)}" ${choice === current ? "selected" : ""}>${esc(choice)}</option>`).join("");
    input = `<select name="${esc(name)}" ${requiredAttr}><option value="">Select ${esc(label.toLowerCase())}</option>${options}</select>`;
  } else {
    const min = type === "number" ? 'min="0" step="any"' : "";
    input = `<input name="${esc(name)}" type="${type}" value="${esc(current)}" ${requiredAttr} ${min}>`;
  }
  return `<div class="field ${type === "textarea" ? "full" : ""}"><label for="field-${esc(name)}">${esc(label)}${required ? " *" : ""}</label>${input.replace(`name="${esc(name)}"`, `id="field-${esc(name)}" name="${esc(name)}"`)}</div>`;
}
function openForm(kind, record = null) {
  const config = forms[kind];
  if (!config) return;
  const edit = record !== null;
  activePetId = edit ? record.id : null;
  document.getElementById("modalTitle").textContent = edit ? `Edit ${config.title.replace(/^Add a |^Add |^Schedule |^Create |^Book /i, "").toLowerCase()}` : config.title;
  const form = document.getElementById("modalForm");
  form.innerHTML = `<div class="form-grid">${config.fields.map((field) => fieldMarkup(field, record ? record[field[0]] : undefined, kind)).join("")}</div><div class="form-actions"><button type="button" class="secondary" onclick="closeModal()">Cancel</button><button class="primary" type="submit">Save changes</button></div>`;
  form.onsubmit = (event) => {
    event.preventDefault();
    const formData = new FormData(form);
    const updated = {};
    for (const [name, rawValue] of formData.entries()) {
      const descriptor = config.fields.find((field) => field[0] === name);
      const inputType = descriptor ? descriptor[2] : "";
      const value = typeof rawValue === "string" ? rawValue.trim() : rawValue;
      updated[name] = inputType === "number" && value !== "" ? Number(value) : value;
    }
    const photo = updated.photo_url;
    if (photo && !safeImageUrl(photo)) {
      toast("Photo URL must use http or https.");
      return;
    }
    if (kind === "checklist") updated.completed = record ? Boolean(record.completed) : false;
    if (kind === "reminder") updated.completed = record ? Boolean(record.completed) : false;
    if (kind === "appointments" || kind === "grooming") {
      const field = kind === "appointments" ? "appointment_at" : "scheduled_at";
      if (updated[field] && Number.isNaN(new Date(updated[field]).getTime())) {
        toast("Enter a valid date and time.");
        return;
      }
    }
    if (kind === "feeding" && updated.status === undefined) updated.status = "PENDING";
    if (kind === "pet" && updated.weight === "") updated.weight = "";
    const recordId = edit ? record.id : `record-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
    const source = edit ? record.source || "user" : "user";
    const next = JSON.parse(JSON.stringify(state));
    const collection = next[config.collection];
    const index = collection.findIndex((item) => String(item.id) === String(recordId));
    const savedRecord = { ...(index >= 0 ? collection[index] : {}), ...updated, id: recordId, source };
    if (index >= 0) collection[index] = savedRecord;
    else collection.push(savedRecord);
    try {
      saveStore(next);
      closeModal();
      toast(edit ? "Changes saved." : "Record added.");
      renderAll();
    } catch (error) {
      toast(error.message);
    }
  };
  const modal = document.getElementById("modal");
  modal.classList.add("open");
  modal.setAttribute("aria-hidden", "false");
  refreshIcons();
  const first = form.querySelector("input,select,textarea");
  if (first) first.focus();
}
function closeModal() {
  const modal = document.getElementById("modal");
  modal.classList.remove("open");
  modal.setAttribute("aria-hidden", "true");
  activePetId = null;
}

function handleAction(event) {
  const button = event.target.closest("[data-action]");
  if (!button) return;
  const { action, kind, id } = button.dataset;
  const record = COLLECTIONS.flatMap((collection) => state[collection].map((item) => ({ ...item, collection }))).find((item) => String(item.id) === String(id));
  if (action === "edit" && record) openForm(kind, record);
  else if (action === "delete") deleteItem(kind, id);
  else if (action === "profile" && record) showPetProfile(record);
  else if (action === "status") changeStatus(kind, id, button.dataset.status);
  else if (action === "complete-reminder") setReminderComplete(id);
  else if (action === "complete-task") setChecklistComplete(id, true);
}
function changeStatus(kind, id, status) {
  const collection = forms[kind].collection;
  const next = JSON.parse(JSON.stringify(state));
  const row = next[collection].find((item) => String(item.id) === String(id));
  if (!row) return toast("That record could not be found.");
  row.status = status;
  try {
    saveStore(next);
    toast(status === "CANCELLED" ? "Appointment cancelled." : "Status updated.");
    renderAll();
  } catch (error) { toast(error.message); }
}
function setReminderComplete(id) {
  updateItem("reminders", id, (row) => { row.completed = true; }, "Reminder completed.");
}
function setChecklistComplete(id, checked) {
  updateItem("checklist", id, (row) => { row.completed = checked; });
}
function updateItem(collection, id, update, successMessage = "") {
  const next = JSON.parse(JSON.stringify(state));
  const row = next[collection].find((item) => String(item.id) === String(id));
  if (!row) return toast("That record could not be found.");
  update(row);
  try {
    saveStore(next);
    if (successMessage) toast(successMessage);
    renderAll();
  } catch (error) { toast(error.message); }
}
function deleteItem(collection, id) {
  if (!COLLECTIONS.includes(collection)) return;
  const selected = state[collection].find((item) => String(item.id) === String(id));
  if (!selected) return toast("That record could not be found.");
  let message = `Delete "${selected.name || selected.title || selected.food_name || selected.task_name || selected.description || "this record"}"?`;
  if (collection === "pets") {
    const linked = COLLECTIONS.filter((key) => key !== "pets").reduce((sum, key) => sum + state[key].filter((row) => String(row.pet_id) === String(id)).length, 0);
    message = `Delete ${selected.name} and ${linked} linked care record${linked === 1 ? "" : "s"}? This cannot be undone.`;
  }
  if (!window.confirm(message)) return;
  const next = JSON.parse(JSON.stringify(state));
  next[collection] = next[collection].filter((item) => String(item.id) !== String(id));
  if (collection === "pets") {
    COLLECTIONS.filter((key) => key !== "pets").forEach((key) => {
      next[key] = next[key].filter((row) => String(row.pet_id) !== String(id));
    });
  }
  try {
    saveStore(next);
    toast("Record deleted.");
    renderAll();
  } catch (error) { toast(error.message); }
}
function showPetProfile(pet) {
  const details = [
    ["Animal", pet.animal_type], ["Breed", pet.breed], ["Gender", pet.gender], ["Date of birth", formatDate(pet.date_of_birth)],
    ["Weight", pet.weight ? `${pet.weight} kg` : ""], ["Adoption date", formatDate(pet.adoption_date)], ["Special notes", pet.special_notes]
  ].filter(([, value]) => value).map(([label, value]) => `<div><span>${esc(label)}</span><strong>${esc(value)}</strong></div>`).join("");
  const image = safeImageUrl(pet.photo_url);
  document.getElementById("modalTitle").textContent = `${pet.name}'s profile`;
  document.getElementById("modalForm").innerHTML = `<div class="profile-view">${image ? `<img src="${esc(image)}" alt="${esc(pet.name)}">` : ""}<div class="profile-details">${details}</div><div class="profile-view-actions">${recordBadge(pet)}<button class="secondary" type="button" onclick="closeModal()">Close</button><button class="primary" type="button" data-action="edit" data-kind="pet" data-id="${esc(pet.id)}">Edit pet</button></div></div>`;
  const modal = document.getElementById("modal");
  modal.classList.add("open");
  modal.setAttribute("aria-hidden", "false");
}
function resetDemoData() {
  if (!window.confirm("Reset all pets and care records to the original demo dataset? This will replace your local changes.")) return;
  try {
    saveStore(sampleData());
    document.getElementById("petSearch").value = "";
    document.getElementById("petTypeFilter").value = "";
    document.getElementById("checklistFilter").value = "today";
    toast("Demo data restored.");
    renderAll();
  } catch (error) { toast(error.message); }
}

function drawCharts() {
  drawBarChart(document.getElementById("expenseChart"), monthlyExpenseData(), "₹");
  drawBarChart(document.getElementById("expenseCategoryChart"), expenseCategoryData(), "₹");
  drawWeightChart(document.getElementById("weightChart"));
}
function monthlyExpenseData() {
  const keys = [];
  const date = new Date();
  date.setDate(1);
  for (let i = 5; i >= 0; i--) {
    const month = new Date(date.getFullYear(), date.getMonth() - i, 1);
    keys.push({ key: localDate(month).slice(0, 7), label: new Intl.DateTimeFormat("en", { month: "short" }).format(month) });
  }
  return { labels: keys.map((item) => item.label), values: keys.map(({ key }) => state.expenses.filter((row) => row.expense_date && row.expense_date.slice(0, 7) === key).reduce((sum, row) => sum + Number(row.amount || 0), 0)) };
}
function expenseCategoryData() {
  const categories = [...new Set(state.expenses.map((row) => row.category || "Others"))].sort();
  return { labels: categories, values: categories.map((category) => state.expenses.filter((row) => (row.category || "Others") === category).reduce((sum, row) => sum + Number(row.amount || 0), 0)) };
}
function canvasContext(canvas) {
  if (!canvas) return null;
  const rect = canvas.getBoundingClientRect();
  if (!rect.width || !rect.height) return null;
  const scale = window.devicePixelRatio || 1;
  canvas.width = Math.round(rect.width * scale);
  canvas.height = Math.round(rect.height * scale);
  const context = canvas.getContext("2d");
  context.scale(scale, scale);
  return { context, width: rect.width, height: rect.height };
}
function drawBarChart(canvas, data, prefix = "") {
  const surface = canvasContext(canvas);
  if (!surface) return;
  const { context: ctx, width, height } = surface;
  ctx.clearRect(0, 0, width, height);
  const left = 44, right = 10, top = 14, bottom = 36;
  const chartWidth = Math.max(0, width - left - right), chartHeight = Math.max(0, height - top - bottom);
  const max = Math.max(1, ...data.values);
  ctx.strokeStyle = "#dde3dc"; ctx.fillStyle = "#6d776f"; ctx.font = "11px DM Sans, sans-serif"; ctx.lineWidth = 1;
  for (let tick = 0; tick <= 4; tick++) {
    const y = top + chartHeight * tick / 4;
    ctx.beginPath(); ctx.moveTo(left, y); ctx.lineTo(width - right, y); ctx.stroke();
    ctx.textAlign = "right"; ctx.textBaseline = "middle";
    ctx.fillText(`${prefix}${Math.round(max * (4 - tick) / 4).toLocaleString("en-IN")}`, left - 6, y);
  }
  const slot = chartWidth / Math.max(data.values.length, 1);
  const barWidth = Math.max(4, Math.min(42, slot * 0.58));
  data.values.forEach((value, index) => {
    const barHeight = chartHeight * value / max;
    const x = left + slot * index + (slot - barWidth) / 2;
    const y = top + chartHeight - barHeight;
    ctx.fillStyle = "#315d50";
    ctx.beginPath(); ctx.roundRect ? ctx.roundRect(x, y, barWidth, Math.max(2, barHeight), 4) : ctx.rect(x, y, barWidth, Math.max(2, barHeight)); ctx.fill();
    ctx.fillStyle = "#6d776f"; ctx.textAlign = "center"; ctx.textBaseline = "top";
    ctx.fillText(data.labels[index] || "", x + barWidth / 2, height - bottom + 10, slot);
  });
}
function drawWeightChart(canvas) {
  const surface = canvasContext(canvas);
  if (!surface) return;
  const { context: ctx, width, height } = surface;
  ctx.clearRect(0, 0, width, height);
  const pets = state.pets.map((pet, index) => ({
    pet,
    color: ["#315d50", "#c98355", "#7186a1", "#8d7a9a"][index % 4],
    rows: state.health.filter((row) => String(row.pet_id) === String(pet.id) && Number(row.weight) > 0).sort((a, b) => a.record_date.localeCompare(b.record_date))
  })).filter((item) => item.rows.length);
  const allWeights = pets.flatMap((item) => item.rows.map((row) => Number(row.weight)));
  if (!allWeights.length) {
    ctx.fillStyle = "#6d776f"; ctx.font = "14px DM Sans, sans-serif"; ctx.textAlign = "center"; ctx.fillText("Add health records with weight to see history.", width / 2, height / 2);
    return;
  }
  const left = 40, right = 14, top = 18, bottom = 38;
  const chartWidth = width - left - right, chartHeight = height - top - bottom;
  const min = Math.max(0, Math.floor(Math.min(...allWeights) - 1));
  const max = Math.ceil(Math.max(...allWeights) + 1);
  ctx.strokeStyle = "#dde3dc"; ctx.fillStyle = "#6d776f"; ctx.font = "11px DM Sans, sans-serif"; ctx.lineWidth = 1;
  for (let tick = 0; tick <= 4; tick++) {
    const y = top + chartHeight * tick / 4;
    ctx.beginPath(); ctx.moveTo(left, y); ctx.lineTo(width - right, y); ctx.stroke();
    ctx.textAlign = "right"; ctx.textBaseline = "middle"; ctx.fillText(`${(max - (max - min) * tick / 4).toFixed(1)} kg`, left - 6, y);
  }
  const allDates = pets.flatMap((item) => item.rows.map((row) => row.record_date)).sort();
  const start = new Date(`${allDates[0]}T12:00:00`).getTime();
  const end = new Date(`${allDates[allDates.length - 1]}T12:00:00`).getTime();
  const range = Math.max(1, end - start);
  pets.forEach(({ pet, color, rows }, petIndex) => {
    ctx.strokeStyle = color; ctx.fillStyle = color; ctx.lineWidth = 2; ctx.beginPath();
    rows.forEach((row, index) => {
      const x = left + chartWidth * (new Date(`${row.record_date}T12:00:00`).getTime() - start) / range;
      const y = top + chartHeight * (max - Number(row.weight)) / Math.max(1, max - min);
      if (index === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
      ctx.fillRect(x - 3, y - 3, 6, 6);
    });
    ctx.stroke();
    ctx.font = "11px DM Sans, sans-serif"; ctx.textAlign = "left"; ctx.fillText(pet.name, left + 10 + petIndex * 80, height - 8);
  });
  ctx.fillStyle = "#6d776f"; ctx.textAlign = "left"; ctx.fillText(formatDate(allDates[0]), left, height - bottom + 12);
  if (allDates[allDates.length - 1] !== allDates[0]) { ctx.textAlign = "right"; ctx.fillText(formatDate(allDates[allDates.length - 1]), width - right, height - bottom + 12); }
}

function respondToAssistant(event) {
  event.preventDefault();
  const input = document.getElementById("chatInput");
  const message = input.value.trim();
  if (!message) return;
  const box = document.getElementById("chatMessages");
  const user = document.createElement("div");
  user.className = "chat user-message";
  user.textContent = message;
  box.appendChild(user);
  input.value = "";
  const lower = message.toLowerCase();
  let reply = "I can help you organize feeding, grooming, reminders, and routine care. For medical questions or changes in your pet's health, please contact a qualified veterinarian.";
  if (/feed|food|meal|water|diet/.test(lower)) reply = "Keep meals consistent with your veterinarian-recommended plan, provide fresh water, and record each meal in Feeding. Food needs vary by age, species, and health.";
  else if (/groom|brush|nail|bath/.test(lower)) reply = "A regular, gentle grooming routine can help you notice changes in skin, coat, ears, and nails. Choose a schedule suited to your pet and ask a groomer or veterinarian about breed-specific needs.";
  else if (/remind|schedule|appointment|vaccine|vaccination|medication/.test(lower)) reply = "You can add a dated item in Reminders or Appointments and track its status there. Confirm medication and vaccination timing with your veterinarian.";
  else if (/weight|health|sick|symptom|allerg|pain|vet|medical/.test(lower)) reply = "I can't assess symptoms or diagnose conditions. Record observations in Health Tracker and contact a qualified veterinarian, especially if symptoms are sudden, severe, or worsening.";
  const assistant = document.createElement("div");
  assistant.className = "chat assistant-message";
  assistant.textContent = reply;
  box.appendChild(assistant);
  box.scrollTop = box.scrollHeight;
}

document.addEventListener("DOMContentLoaded", () => {
  initializeStore();
  bindNavigation();
  renderAll();
});
