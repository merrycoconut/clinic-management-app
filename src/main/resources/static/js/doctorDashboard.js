import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./utils/patientRows.js";
import { tokenCheck } from "./utils/util.js";

let patientName = null;
let selectedDate = getTodayDate();

// Initial Render on Page Load:
document.addEventListener("DOMContentLoaded", () => {
  // Call renderContent() (if used).

  // Set and load today's appoinement by default.
  const datePicker = document.getElementById("datePicker");
  if (datePicker) {
    datePicker.value = getTodayDate();
  }

  loadAppointments();

  // Update patient name
  document.getElementById("searchBar")?.addEventListener("change", (e) => {
    patientName = e.target.value.trim() || null;
    loadAppointments();
  });

  // Update date selection with today's date
  document.getElementById("todayButton")?.addEventListener("click", () => {
    selectedDate = getTodayDate();
    if (datePicker) {
      datePicker.value = selectedDate;
    }
    loadAppointments();
  });

  // Update selected date
  document.getElementById("datePicker")?.addEventListener("change", (e) => {
    selectedDate = e.target.value || getTodayDate(); // if the selection is empty, set today
    loadAppointments();
  });
});

async function loadAppointments() {
  const tableBody = document.getElementById("patientTableBody");
  if (!tableBody) {
    return;
  }

  const token = localStorage.getItem("token");
  if (!tokenCheck(token).success) {
    return;
  }

  try {
    const response = await getAllAppointments(selectedDate, patientName, token);

    // Clear existing content in the table.
    tableBody.innerHTML = "";

    // If failed response
    if (!response.success) {
      renderMessageRow(
        tableBody,
        "Failed to load appointments. Please check your input.",
      );
      return;
    }

    // If success response but no appointments are found:
    if (response.success && response.data.length === 0) {
      renderMessageRow(tableBody, `No Appointments found for ${selectedDate}.`);
      return;
    }

    // If success response and appointments exist:
    for (let patient of response.data) {
      const row = createPatientRow(patient);
      tableBody.appendChild(row);
    }
  } catch (error) {
    console.error(error);
    renderMessageRow(
      tableBody,
      "Something went wrong. Please try again in a few moments.",
    );
  }
}

function getTodayDate() {
  const now = new Date();

  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const date = String(now.getDate()).padStart(2, "0");

  return `${year}-${month}-${date}`;
}

function renderMessageRow(ele, message) {
  const row = document.createElement("tr");

  const td = document.createElement("td");
  td.colSpan = 5;
  td.textContent = message;

  row.appendChild(td);
  ele.appendChild(row);
}
