import { API_BASE_URL } from "./utils/config.js";
import { parseJson } from "./utils/util.js";
import { openModal } from "./components/modals.js";

const ADMIN_API = API_BASE_URL + "/admin/login";
const DOCTOR_API = API_BASE_URL + "/doctor/login";
const PATIENT_API = API_BASE_URL + "/patient/login";

const DASHBOARDS = {
  admin: "/dashboard/admin",
  doctor: "/dashboard/doctor",
  patient: "/dashboard/patient",
};

document.addEventListener("DOMContentLoaded", () => {
  document.getElementById("adminBtn")?.addEventListener("click", () => {
    openModal("adminLogin", adminLoginHandler);
  });
  document.getElementById("patientBtn")?.addEventListener("click", () => {
    openModal("patientLogin", patientLoginHandler);
  });
  document.getElementById("doctorBtn")?.addEventListener("click", () => {
    openModal("doctorLogin", doctorLoginHandler);
  });
});

export async function adminLoginHandler() {
  await loginHelper("admin", ADMIN_API);
}

export async function doctorLoginHandler() {
  await loginHelper("doctor", DOCTOR_API);
}

export async function patientLoginHandler() {
  await loginHelper("patient", PATIENT_API);
}

// Saves the logged-in user's role and opens the matching dashboard.
function selectRole(role) {
  localStorage.setItem("userRole", role);
  window.location.href = DASHBOARDS[role];
}

async function loginHelper(role, API) {
  try {
    const identifier = document.getElementById("username").value;
    const password = document.getElementById("password").value;
    const roleInfo = { identifier, password };

    const response = await fetch(API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(roleInfo),
    });

    const data = await parseJson(response);

    if (!response.ok) {
      alert("Invalid credentials! ");
      return;
    }

    localStorage.setItem("token", data.res);
    selectRole(role);
  } catch (error) {
    console.error(error);
    alert("Something went wrong. Please try again.");
  }
}
