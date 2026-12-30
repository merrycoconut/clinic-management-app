// TODO-1: display availability. Note: you can join an array with join(", ") to display multiple times)
// TODO-2: use input to render modal
import { getPatientData } from "../services/patientServices.js";
import { deleteDoctor } from "../services/doctorServices.js";
import { renderAfterEleErrorMsg } from "../utils/render.js";
import { openModal } from "./modals.js";

export function createDoctorCard(doctor) {
  const cardDiv = document.createElement("div");
  cardDiv.classList.add("doctor-card");

  // Fetch the User’s Role
  const role = localStorage.getItem("userRole");

  const contentDiv = document.createElement("div");
  contentDiv.classList.add("card-content");

  const name = document.createElement("p");
  name.textContent = "Dr. " + doctor.name;
  name.classList.add("card-title");

  const specialty = document.createElement("p");
  specialty.textContent = "Specialization: " + doctor.specialty;

  const email = document.createElement("p");
  email.textContent = "Email: " + doctor.email;

  // TODO-1
  const availability = document.createElement("p");
  availability.textContent = "Avaliable: " + doctor.availability;

  contentDiv.appendChild(name);
  contentDiv.appendChild(specialty);
  contentDiv.appendChild(email);
  contentDiv.appendChild(availability);

  // Create Button Container
  const actionsDiv = document.createElement("div");
  actionsDiv.classList.add("card-actions");
  let btn;

  // Conditionally Add Buttons Based on Role
  if (role === "admin") {
    btn = createDeleteBtn(doctor);
  } else if (role === "patient") {
    btn = createBookBtn(() => {
      alert("Patient needs to login first.");
    });
  } else if (role === "loggedPatient") {
    btn = createBookBtn(async (e) => {
      const token = localStorage.getItem("token");
      const patientData = await getPatientData(token);
      showBookingOverlay(e, doctor, patientData);
    });
  }

  // No button when the role is missing or has no action
  if (btn) {
    actionsDiv.appendChild(btn);
  }
  cardDiv.appendChild(contentDiv);
  cardDiv.appendChild(actionsDiv);

  return cardDiv;
}

function createDeleteBtn(doctor) {
  const deleteBtn = document.createElement("button");
  deleteBtn.classList.add("btn");
  deleteBtn.classList.add("delete-btn");
  deleteBtn.textContent = "Delete";

  deleteBtn.addEventListener("click", async () => {
    const isDelete = confirm("Are you sure you want to delete this doctor"); // return true or false
    if (!isDelete) {
      return;
    }

    const token = localStorage.getItem("token");

    try {
      const response = await deleteDoctor(doctor.id, token);
      if (!response.success) {
        renderAfterEleErrorMsg(
          deleteBtn,
          "Failed to delete doctor. Please check your input. ",
        );
        return;
      }

      alert(response.message);
    } catch (error) {
      console.error(error);
      renderAfterEleErrorMsg(
        deleteBtn,
        "Something went wrong. Please try again in a few moments.",
      );
    }
  });

  return deleteBtn;
}

function createBookBtn(fn) {
  const bookBtn = document.createElement("button");
  bookBtn.classList.add("btn");
  bookBtn.classList.add("book-btn");
  bookBtn.textContent = "Book Now";
  bookBtn.addEventListener("click", fn);
  return bookBtn;
}

// TODO-2
function showBookingOverlay(e, doctor, patientData) {
  openModal("bookAppointment");
}
