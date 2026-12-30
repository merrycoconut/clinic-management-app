import { API_BASE_URL } from "./utils/config.js";
import { parseJson } from "./utils/util.js";
import { openModal } from "./components/modals.js";

const ADMIN_API = API_BASE_URL + "/admin/login";
const DOCTOR_API = API_BASE_URL + "/doctor/login";
const PATIENT_API = API_BASE_URL + "/patient/login";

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

async function loginHelper(role, API) {
  try {
    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;
    const roleInfo = { email, password };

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

    localStorage.setItem("token", data.token);
    selectRole(role);
  } catch (error) {
    console.error(error);
    alert("Something went wrong. Please try again.");
  }
}
