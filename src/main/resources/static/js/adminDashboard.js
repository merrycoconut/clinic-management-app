// TODO-1: correctly collect doctor object

import { openModal, closeModal } from "./components/modals.js";
import {
  getDoctors,
  filterDoctors,
  addDoctor,
} from "./services/doctorServices.js";
import { tokenCheck } from "./utils/util.js";
import { renderDoctorCards, renderErrorMsg } from "./utils/render.js";

document.addEventListener("DOMContentLoaded", () => {
  // Load Doctor Cards on Page Load
  loadDoctorCards();

  // Implement Search and Filter Logic
  document
    .getElementById("searchBar")
    ?.addEventListener("input", filterDoctorsOnChange);
  document
    .getElementById("filterTime")
    ?.addEventListener("change", filterDoctorsOnChange);
  document
    .getElementById("filterSpecialty")
    ?.addEventListener("change", filterDoctorsOnChange);

  // Add event listener to the "Add Doctor" button
  document.getElementById("addDocBtn")?.addEventListener("click", () => {
    openModal("addDoctor", adminAddDoctor);
  });
});

// Fetch all doctors and display them in the dashboard.
async function loadDoctorCards() {
  try {
    const res = await getDoctors();

    if (!res.success) {
      renderErrorMsg("Failed to load doctors. ");
      return;
    }

    renderDoctorCards(res.data);
  } catch (error) {
    console.error(error);
    renderErrorMsg("Something went wrong. Please try again in a few moments.");
  }
}

// Filter doctors
async function filterDoctorsOnChange() {
  // Gathers current filter/search values
  const name = document.getElementById("searchBar")?.value.trim() || null;
  const time = document.getElementById("filterTime")?.value || null;
  const specialty = document.getElementById("filterSpecialty")?.value || null;

  try {
    const res = await filterDoctors(name, time, specialty);
    if (!res.success) {
      renderErrorMsg(
        "Failed to load doctor. Please check your input and filter. ",
      );
      return;
    }
    renderDoctorCards(res.data);
  } catch (error) {
    console.error(error);
    renderErrorMsg("Something went wrong. Please try again in a few moments.");
  }
}

export async function adminAddDoctor(event) {
  // TODO-1
  const doctor = event.target.value;

  // Verifies that a valid login token exists (to authenticate the admin).
  const token = localStorage.getItem("token");
  if (!tokenCheck(token).success) {
    return;
  }

  try {
    // Send a POST request using saveDoctor() from './services/doctorServices.js'
    const res = await addDoctor(doctor, token);

    if (!res.success) {
      renderErrorMsg("Failed to add doctor. Please check your input. ");
      return;
    }

    closeModal();
    alert("Add doctor successfully! ");
    loadDoctorCards(); // reloads the page or doctor list
  } catch (error) {
    console.error(error);
    renderErrorMsg("Something went wrong. Please try again in a few moments.");
  }
}
