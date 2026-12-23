import { API_BASE_URL } from "../config/config.js";

const APPO_API = API_BASE_URL + "/appointments";

export async function getAllAppointments(selectedDate, patientName, token) {
  try {
    const url = new URL(APPO_API);

    if (selectedDate) {
      url.searchParams.set("date", selectedDate);
    }

    if (patientName) {
      url.searchParams.set("patientname", patientName);
    }

    const response = await fetch(url, {
      headers: { Authorization: `Bearer ${token}` },
      method: "GET",
    });

    const body = await response.json().catch(() => ({}));

    if (!response.ok) {
      return {
        success: false,
        message: "Failed get appointments. ",
      };
    }

    return {
      success: true,
      data: body.res,
      message: "Successfully get appointments.",
    };
  } catch (error) {
    console.error(error);
    return {
      success: false,
      message:
        error.message ||
        "Something went wrong. Please try again in a few moments. ",
    };
  }
}

export async function bookAppointment(appointment, token) {
  const response = await fetch(APPO_API, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(appointment),
  });

  const body = await response.json().catch(() => ({}));
  if (!response.ok) {
    return {
      success: false,
      message: body.message || "Failed book appointments. ",
    };
  }
  return { success: true, message: body.message };
}
