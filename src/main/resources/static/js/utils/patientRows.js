// TODO: check date structure of patient

import { openModal } from "../components/modals.js";

export function createPatientRow(patient) {
  const row = document.createElement("tr");

  for (let d of patient) {
    if (d === "prescription") {
      const btn = document.createElement("button");
      btn.classList.add("prescription-btn");
      btn.textContent = "📋";
      btn.addEventListener("click", () => openModal("viewPrescription"));

      const td = document.createElement("td");
      td.appendChild(btn);
      row.appendChild(td);
      continue;
    }
    row.appendChild(`<td scope="row">${d}</td>`);
  }

  return row;
}
