// addDocBtn, patientLoginBtn and patientSignUpBtn get their click listeners in
// adminDashboard.js and patientDashboard.js.

import { tokenCheck } from "../utils/util.js";

document.addEventListener("DOMContentLoaded", renderHeader);

function renderHeader() {
  // Checks the current page.We don't want to show the role-based header on the homepage
  if (window.location.pathname.endsWith("/")) {
    localStorage.removeItem("userRole");
    localStorage.removeItem("token");
  }

  //  Looks at the user's role and login token in localStorage ,to determine which header layout to show.
  const role = localStorage.getItem("userRole");
  const token = localStorage.getItem("token");

  // Add the condition to check invalid handle button.
  if (role === "loggedPatient" || role === "admin" || role === "doctor") {
    if (!tokenCheck(token)) {
      return;
    }
  }

  let headerContent = `
    <div class="header-title-div">
      <img width="50" src="/image/icon.png" />
      <p class="header-title">Hospital CMS</p>
    </div>`;

  // Injects the appropriate header HTML into the page.
  if (role == "admin") {
    headerContent += `
      <div class="header-action-div">
        <button
          id="addDocBtn"
          class="header-action"
        >
          Add Doctor
        </button>
        <a class="header-action" id="logoutBtn" href="#">Logout</a>
      </div>`;
  }

  // doctor: Show "Home" and Logout
  if (role == "doctor") {
    headerContent += `
      <div class="header-action-div">
        <a class="header-action" href="/home">Home</a>  
        <a class="header-action" id="logoutBtn" href="#">Logout</a>
      </div>`;
  }

  // patient: Show "Login" and "Sign Up"
  if (role == "patient") {
    headerContent += `
      <div class="header-action-div">
        <button
          id="patientLoginBtn"
          class="header-action"
        >
          Login
        </button>
        <button
          id="patientSignUpBtn"
          class="header-action"
        >
          Sign Up
        </button>
      </div>`;
  }

  // loggedPatient: Show "Home", "Appointments", and Logout
  if (role == "loggedPatient") {
    headerContent += `
      <div class="header-action-div">
        <a class="header-action" href="/home">Home</a>
        <a class="header-action" href="/appointments">Appointments</a>
        <a class="header-action" id="logoutPatientBtn" href="#">Logout</a>
      </div>`;
  }

  const headerDiv = document.getElementById("header");
  headerDiv.innerHTML = headerContent;

  document.getElementById("logoutBtn")?.addEventListener("click", (e) => {
    e.preventDefault(); // don't follow href="#"
    logout();
  });
  document
    .getElementById("logoutPatientBtn")
    ?.addEventListener("click", (e) => {
      e.preventDefault();
      logoutPatient();
    });
}

function logout() {
  //Remove both token and userRole from localStorage.
  localStorage.removeItem("userRole");
  localStorage.removeItem("token");

  window.location.href = "/";
}

// For patient we can retain their "role" as just patient, not loggedPatient, to show login/signup again.
function logoutPatient() {
  // Remove token
  localStorage.removeItem("token");

  // Set role back to "patient"
  localStorage.setItem("userRole", "patient");

  window.location.href = "/patientDashboard.html";
}
