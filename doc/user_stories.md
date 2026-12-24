# User Stories

User stories for the three roles in the Smart Clinic Management System: Admin, Patient and Doctor.

- **Priority:** High, Medium or Low
- **Story points:** estimated effort, using 1, 2, 3, 5 or 8

## Admin User Stories

### Admin Story 1: Log into the portal

_As an admin, I want to log into the portal with my username and password, so that I can manage the platform securely._

**Acceptance Criteria:**

1. The admin can log in with a valid username and password.
2. An error message appears if the username or password is wrong.
3. After logging in, the admin is taken to the admin dashboard.

**Priority:** High  
**Story Points:** 3

### Admin Story 2: Log out of the portal

_As an admin, I want to log out of the portal, so that I can protect access to the system._

**Acceptance Criteria:**

1. A logout option is visible on the admin dashboard.
2. Logging out ends the session and returns the admin to the home page.
3. The admin dashboard cannot be opened again without logging in.

**Priority:** High  
**Story Points:** 1

### Admin Story 3: Manage users

_As an admin, I want to add, view, update and delete admins, doctors and patients, so that user records stay accurate and up to date._

**Acceptance Criteria:**

1. The admin can view a list of users.
2. The admin can add a user by filling in all the required details.
3. The admin can update or delete an existing user.
4. An error message appears if required details are missing or the email is already used.
5. The admin is asked to confirm before a user is deleted.

**Priority:** High  
**Story Points:** 8

### Admin Story 4: Manage appointments

_As an admin, I want to create, view, update and delete appointments, so that I can keep the clinic schedule correct._

**Acceptance Criteria:**

1. The admin can view all appointments.
2. The admin can create, change or delete an appointment.
3. A doctor cannot be booked twice for the same time.
4. A message confirms that the change was saved.

**Priority:** Medium  
**Story Points:** 5

### Admin Story 5: Run the monthly appointment report

_As an admin, I want to run a stored procedure in the MySQL CLI to get the number of appointments per month, so that I can track usage statistics._

**Acceptance Criteria:**

1. The stored procedure can be run from the MySQL CLI.
2. The result shows the number of appointments for each month.
3. The numbers match the records in the appointment table.

**Priority:** Medium  
**Story Points:** 3

## Patient User Stories

### Patient Story 1: Browse doctors without logging in

_As a patient, I want to view a list of doctors without logging in, so that I can explore my options before registering._

**Acceptance Criteria:**

1. The doctor list can be opened without an account.
2. Each doctor's name, specialty and available times are shown.
3. The patient can search by name and filter by specialty or time.
4. The patient is asked to log in when trying to book.

**Priority:** High  
**Story Points:** 3

### Patient Story 2: Sign up for an account

_As a patient, I want to sign up using my email and password, so that I can book appointments._

**Acceptance Criteria:**

1. The patient can sign up with a name, email, password, phone number and address.
2. An error message appears if the email or phone number is already registered.
3. Invalid details, such as a badly formatted email, are rejected with a clear message.
4. A confirmation message appears after signing up.

**Priority:** High  
**Story Points:** 3

### Patient Story 3: Log into the portal

_As a patient, I want to log into the portal with my email and password, so that I can manage my bookings._

**Acceptance Criteria:**

1. The patient can log in with a valid email and password.
2. An error message appears if the email or password is wrong.
3. After logging in, the patient can see the booking options.

**Priority:** High  
**Story Points:** 3

### Patient Story 4: Log out of the portal

_As a patient, I want to log out of the portal, so that I can keep my account secure._

**Acceptance Criteria:**

1. A logout option is visible while the patient is logged in.
2. Logging out ends the session.
3. Appointments cannot be viewed or booked after logging out.

**Priority:** High  
**Story Points:** 1

### Patient Story 5: Book an appointment

_As a patient, I want to book an hour-long appointment, so that I can consult with a doctor._

**Acceptance Criteria:**

1. The patient must be logged in to book.
2. Only the doctor's available time slots are shown.
3. The appointment lasts one hour and must be in the future.
4. A confirmation message appears after booking.
5. The booked slot is no longer available to other patients.

**Priority:** High  
**Story Points:** 5

### Patient Story 6: View upcoming appointments

_As a patient, I want to view my upcoming appointments, so that I can prepare for them._

**Acceptance Criteria:**

1. The patient must be logged in to view appointments.
2. Each appointment shows the doctor's name, date and time.
3. The patient can only see their own appointments.
4. A message appears if there are no upcoming appointments.

**Priority:** Medium  
**Story Points:** 3

## Doctor User Stories

### Doctor Story 1: Log into the portal

_As a doctor, I want to log into the portal with my email and password, so that I can manage my appointments._

**Acceptance Criteria:**

1. The doctor can log in with a valid email and password.
2. An error message appears if the email or password is wrong.
3. After logging in, the doctor is taken to the doctor dashboard.

**Priority:** High  
**Story Points:** 3

### Doctor Story 2: Log out of the portal

_As a doctor, I want to log out of the portal, so that I can protect my data._

**Acceptance Criteria:**

1. A logout option is visible on the doctor dashboard.
2. Logging out ends the session and returns the doctor to the home page.
3. The doctor dashboard cannot be opened again without logging in.

**Priority:** High  
**Story Points:** 1

### Doctor Story 3: View my appointment calendar

_As a doctor, I want to view my appointment calendar, so that I can stay organized._

**Acceptance Criteria:**

1. Today's appointments are shown by default.
2. The doctor can choose another date.
3. Each appointment shows the patient's name and the time.
4. A message appears if there are no appointments on that date.

**Priority:** High  
**Story Points:** 5

### Doctor Story 4: Mark my unavailability

_As a doctor, I want to mark the times when I am unavailable, so that patients can only book the slots that are open._

**Acceptance Criteria:**

1. The doctor can mark a time slot as unavailable.
2. Unavailable slots are not shown to patients.
3. A slot that is already booked cannot be marked unavailable.
4. The doctor can make a slot available again.

**Priority:** High  
**Story Points:** 5

### Doctor Story 5: Update my profile

_As a doctor, I want to update my specialization and contact information, so that patients have up-to-date information._

**Acceptance Criteria:**

1. The doctor can edit their specialty, phone number and email.
2. Invalid details are rejected with a clear message.
3. Patients see the new details after they are saved.

**Priority:** Medium  
**Story Points:** 3

### Doctor Story 6: View patient details

_As a doctor, I want to view the patient details for my upcoming appointments, so that I can be prepared._

**Acceptance Criteria:**

1. The doctor can open the patient's details from an appointment.
2. The patient's name, phone number and address are shown.
3. The doctor can only view patients who have an appointment with them.

**Priority:** High  
**Story Points:** 3
