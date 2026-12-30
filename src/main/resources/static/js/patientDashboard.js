// TODO-1: Store JWT token in localStorage
// TODO-2: Redirects user to loggedPatientDashboard.html

import { closeModal, openModal } from "./components/modals.js";
import { getDoctors, filterDoctors } from "./services/doctorServices.js";
import { patientSignup, patientLogin } from "./services/patientServices.js";
import {
  renderDoctorCards,
  renderErrorMsg,
  renderAfterEleErrorMsg,
} from "./utils/render.js";

document.addEventListener("DOMContentLoaded", () => {
  loadDoctorCards();

  // The Signup button (#patientSignup) → opens the patientSignup modal.
  document.getElementById("patientSignUpBtn")?.addEventListener("click", () => {
    openModal("signUpPatient", signupPatient);
  });

  // The Login button (#patientLogin) → opens the patientLogin modal.
  document.getElementById("patientLoginBtn")?.addEventListener("click", () => {
    openModal("patientLogin", loginPatient);
  });

  document
    .getElementById("searchBar")
    ?.addEventListener("input", filterDoctorsOnChange);
  document
    .getElementById("filterTime")
    ?.addEventListener("change", filterDoctorsOnChange);
  document
    .getElementById("filterSpecialty")
    ?.addEventListener("change", filterDoctorsOnChange);
});

async function loadDoctorCards() {
  try {
    const doctors = await getDoctors();
    if (!doctors) {
      renderErrorMsg("Failed to load doctors. Please check your input. ");
      return;
    }

    renderDoctorCards(doctors);
  } catch (error) {
    console.error(error);
    renderErrorMsg("Something went wrong. Please try again in a few moments.");
  }
}

async function filterDoctorsOnChange() {
  // Gathers current values from all three controls at once
  const name = document.getElementById("searchBar")?.value.trim() || null;
  const time = document.getElementById("filterTime")?.value || null;
  const specialty = document.getElementById("filterSpecialty")?.value || null;

  try {
    const response = await filterDoctors(name, time, specialty);

    // if response failed
    if (!response.success) {
      renderErrorMsg("Failed to load doctors. Please check your input. ");
      return;
    }

    renderDoctorCards(response.data);
  } catch (error) {
    console.error(error);
    renderErrorMsg("Something went wrong. Please try again in a few moments.");
  }
}

async function signupPatient(event) {
  // Prevent the browser's default form submission
  event.preventDefault();
  const btn = event.currentTarget;

  const form = document.getElementById("form");
  const formData = Object.fromEntries(new FormData(form));

  try {
    const response = await patientSignup(formData);

    if (!response.success) {
      renderAfterEleErrorMsg(btn, "Failed sign up patient. ");
      return;
    }

    alert("Sign up successfully! ");
    closeModal(); // close sign up modal
    window.location.reload(); // reload page
    openModal("patientLogin", loginPatient); // open login modal
  } catch (error) {
    console.error(error);
    renderAfterEleErrorMsg(
      btn,
      "Something went wrong. Please try again in a few moments.",
    );
  }
}

async function loginPatient(event) {
  event.preventDefault();
  const btn = event.currentTarget;

  const form = document.getElementById("form");
  const formData = Object.fromEntries(new FormData(form));

  try {
    const response = await patientLogin(formData);

    if (!response.success) {
      renderAfterEleErrorMsg(btn, "Failed login patient. ");
      return;
    }

    // On success:
    // TODO-1
    // TODO-2
  } catch (error) {
    console.error(error);
    renderAfterEleErrorMsg(
      btn,
      "Something went wrong. Please try again in a few moments.",
    );
  }
}
