import { createDoctorCard } from "../components/doctorCard.js";

export function renderDoctorCards(data) {
  // Clears existing content.
  const contentDiv = document.getElementById("content");
  if (!contentDiv) {
    return;
  }
  contentDiv.innerHTML = "";

  if (!Array.isArray(data) || data.length === 0) {
    renderErrorMsg("No doctors found. ");
    return;
  }

  // Iterates through results and injects
  for (let doctor of data) {
    contentDiv.appendChild(createDoctorCard(doctor));
  }
}

export function renderErrorMsg(msg) {
  const contentDiv = document.getElementById("content");
  contentDiv.innerHTML = `<p>${msg}</p>`;
}

export function renderAfterEleErrorMsg(ele, msg) {
  const ele = document.getElementById(ele);
  const p = document.createElement("p");
  p.textContent = msg;
  ele.after(p);
}
