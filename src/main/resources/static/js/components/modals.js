// TODO-1: how to display and collect availability time

// onSubmit (optional): called with the click event when the modal's submit button is clicked.
export function openModal(type, onSubmit) {
  let modalContent = "";

  // 'signUpPatient' → inputs for patient details + Sign up button.
  if (type === "signUpPatient") {
    modalContent = `
        <h3>Patient Sign Up</h3>
        <form id="form">
            <section class="input-section">
                <label for="name"> Name</label>
                <input id="name" name="name" type="text" />
            </section>
            <section class="input-section">
                <label for="email"> Email</label>
                <input id="email" name="email" type="email" />
            </section>
            <section class="input-section">
                <label for="password"> Password</label>
                <input id="password" name="password" type="password" />
            </section>
            <section class="input-section">
                <label for="mobile"> Mobile number</label>
                <input id="mobile" name="phone" type="tel" />
            </section>
            <section class="input-section">
                <label for="address"> Address</label>
                <input id="address" name="address" type="text" />
            </section>
            <div class="btns">
                <button
                    id="patientSignUpBtn"
                    class="btn modal-btn"
                    type="submit"
                >
                    Sign up
                </button>
                <button class="btn modal-btn close-modal-btn" id="closeModal" type="button">
                    Cancel
                </button>
            </div>
        </form>`;
  }

  // 'adminLogin' → inputs for username and password + a Login button.
  if (type === "adminLogin") {
    modalContent = `
        <h3>Admin Login</h3>
        <section class="input-section">
            <label for="username"> Username</label>
            <input id="username" type="text" />
        </section>
        <section class="input-section">
            <label for="password"> Password</label>
            <input id="password" type="password" />
        </section>
        <div class="btns">
            <button id="adminLoginBtn" class="btn modal-btn" type="submit">Login</button>
            <button class="btn modal-btn close-modal-btn" id="closeModal">
                Cancel
            </button>
        </div>`;
  }

  // 'doctorLogin' → inputs for email and password + a Login button.
  if (type === "doctorLogin") {
    modalContent = `
        <h3>Doctor Login</h3>
        <section class="input-section">
            <label for="username"> Email</label>
            <input id="username" type="email" />
        </section>
        <section class="input-section">
            <label for="password"> Password</label>
            <input id="password" type="password" />
        </section>
        <div class="btns">
            <button id="doctorLoginBtn" class="btn modal-btn" type="submit">Login</button>
            <button class="btn modal-btn close-modal-btn" id="closeModal" type="button">
                Cancel
            </button>
        </div>`;
  }

  // 'patientLogin' → inputs for email and password + a Login button.
  if (type === "patientLogin") {
    modalContent = `
        <h3>Patient Login</h3>
        <form id="form">
            <section class="input-section">
                <label for="username"> Email</label>
                <input id="username" name="identifier" type="email" />
            </section>
            <section class="input-section">
                <label for="password"> Password</label>
                <input id="password" name="password" type="password" />
            </section>
            <div class="btns">
                <button id="patientLoginBtn" class="btn modal-btn" type="submit">Login</button>
                <button class="btn modal-btn close-modal-btn" id="closeModal" type="button">
                    Cancel
                </button>
            </div>
        </form>`;
  }

  // 'addDoctor' → inputs for doctor details + a submit button.
  // TODO-1
  if (type === "addDoctor") {
    modalContent = `
        <h3>Add Doctor</h3>
        <section class="input-section">
            <label for="name"> Name</label>
            <input id="name" type="text" />
        </section>        
        <section class="input-section">
            <label for="email"> Email</label>
            <input id="email" type="email" />
        </section>
        <section class="input-section">
            <label for="password"> Password</label>
            <input id="password" type="password" />
        </section>
        <section class="input-section">
            <label for="specialty"> Specialty</label>
            <input id="specialty" type="text" />
        </section>  
        <section class="input-section">
            <label for="mobile"> Mobile number</label>
            <input id="mobile" type="tel" />
        </section>  
        <section class="input-section">
            <label for="availability"> Availability time</label>
            <input id="availability" type="text" />
        </section>  
        <div class="btns">
            <button id="doctorSignUpBtn" class="btn modal-btn" type="submit">Login</button>
            <button class="btn modal-btn close-modal-btn" id="closeModal">
                Cancel
            </button>
        </div>`;
  }

  // TODO-1
  if (type === "bookAppointment") {
    modalContent = `
        <h3>Book Appointment</h3>
        <section class="input-section">
          <label for="patientName"> Patient Name</label>
          <input class="unchange-input" id="patientName" type="text" value="John Doe" />
        </section>
        <section class="input-section">
          <label for="doctorName"> Doctor Name</label>
          <input id="doctorName" type="text" value="Jenny Doe" />
        </section>
        <section class="input-section">
          <label for="appointmentDate"> Date</label>
          <input id="appointmentDate" type="date" />
        </section>
        <section class="input-section">
          <label for="appointmentTime"> Time</label>
          <select id="appointmentTime" class="drop-down">
            <option value="0910">09:00-10:00</option>
            <option value="0910">09:00-10:00</option>
            <option value="0910">09:00-10:00</option>
          </select>
        </section>
        <div class="btns">
          <button
            id="bookAppointmentBtn"
            class="btn modal-btn"
            type="submit"
          >
            Book Appointment
          </button>
          <button class="btn modal-btn close-modal-btn" id="closeModal">
            Cancel
          </button>
        </div>`;
  }

  if (type === "viewPrescription") {
    modalContent = `
        <h3>View Prescription</h3>
        <section class="input-section">
          <label for="patientName"> Patient Name</label>
          <input class="unchange-input" id="patientName" type="text" value="John Doe" />
        </section>
        <section class="input-section">
          <label for="medicineName"> Medicine Names</label>
          <input id="medicineName" type="text" value="Vitamin C tablets" />
        </section>
        <section class="input-section">
          <label for="dosageInstructions"> Dosage Instructions</label>
          <textarea id="dosageInstructions" rows="4" >Twice a day</textarea>
        </section>
        <section class="input-section">
          <label for="additionalNotes"> Additional Notes</label>
          <textarea id="additionalNotes" rows="4" >NA</textarea>
        </section>
        <button class="btn close-modal-btn" id="closeModal">Cancel</button>`;
  }

  const modalBody = document.getElementById("modal-body");
  modalBody.innerHTML = modalContent;
  document.getElementById("modal").style.display = "flex"; // show modal

  // The submit button's click handler sends the data, so stop the browser from
  // submitting the form itself and reloading the page
  modalBody
    .querySelector("form")
    ?.addEventListener("submit", (e) => e.preventDefault());

  // Search inside the modal, because the header has buttons with the same ids
  if (onSubmit) {
    modalBody
      .querySelector('button[type="submit"]')
      ?.addEventListener("click", onSubmit);
  }

  // When the cancel button is clicked, hide modal
  modalBody.querySelector("#closeModal")?.addEventListener("click", closeModal);
}

export function closeModal() {
  document.getElementById("modal").style.display = "none"; // hide modal
}
