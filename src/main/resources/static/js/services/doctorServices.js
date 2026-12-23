import { API_BASE_URL } from "../utils/config.js";
import { tokenCheck, parseJson } from "../utils/util.js";

const DOCTOR_API = API_BASE_URL + "/doctor";

export async function getDoctors() {
  // Sends a GET request to the doctor endpoint.
  try {
    const getDoctorsAPI = DOCTOR_API;

    const response = await fetch(getDoctorsAPI, {
      method: "GET",
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        data: [],
        message: body.message || "Failed to get doctor. ",
      };
    }

    return {
      success: true,
      data: body.res,
      message: body.message || "Get doctor successfully. ",
    };
  } catch (error) {
    console.error(error);
    return {
      success: false,
      data: [],
      message:
        error.message ||
        "Something went wrong. Please try again in a few moments. ",
    };
  }
}

export async function deleteDoctor(id, token) {
  const tokenCheckRes = tokenCheck(token);

  if (!tokenCheckRes.success) {
    return tokenCheckRes;
  }

  try {
    const deleteDoctorAPI = `${DOCTOR_API}/${id}`;
    const response = await fetch(deleteDoctorAPI, {
      headers: {
        Authorization: `Bearer ${token}`,
      },
      method: "DELETE",
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        message:
          body.message || `Failed to delete doctor (HTTP ${response.status}).`,
      };
    }

    return {
      success: true,
      message: body.message || "Deleted doctor successfully.",
    };
  } catch (error) {
    console.error(error);
    return {
      success: false,
      message:
        error.message ||
        "Something went wrong. Please try again in a few moments",
    };
  }
}

export async function addDoctor(doctor, token) {
  const tokenCheckRes = tokenCheck(token);

  if (!tokenCheckRes.success) {
    return tokenCheckRes;
  }

  try {
    const addDoctorAPI = DOCTOR_API;
    const response = await fetch(addDoctorAPI, {
      method: "POST",
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify(doctor),
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        message:
          body.message || `Failed to add doctor (HTTP ${response.status}).`,
      };
    }

    return {
      success: true,
      message: body.message || "Add doctor successfully. ",
    };
  } catch (error) {
    console.error(error);

    return {
      success: false,
      message:
        error.message ||
        "Something went wrong. Please try again in a few moments",
    };
  }
}

export async function filterDoctors(name, time, specialty) {
  try {
    const url = new URL(`${DOCTOR_API}/filter`);

    if (name) {
      url.searchParams.set("name", name);
    }

    if (time) {
      url.searchParams.set("time", time);
    }

    if (specialty) {
      url.searchParams.set("specialty", specialty);
    }

    const response = await fetch(url, {
      method: "GET",
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        data: [],
        message: body.message || "Failed filter doctors. ",
      };
    }

    return {
      success: true,
      data: body.res,
      message: body.message || "Filter doctors successfully. ",
    };
  } catch (error) {
    console.error(error);
    return {
      success: false,
      data: [],
      message:
        error.message ||
        "Something went wrong. Please try again in a few moments",
    };
  }
}
