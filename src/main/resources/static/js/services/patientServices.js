import { API_BASE_URL } from "../utils/config.js";
import { tokenCheck, parseJson } from "../utils/util.js";

const PATIENT_API = API_BASE_URL + "/patient";

export async function patientSignup(data) {
  try {
    const response = await fetch(`${PATIENT_API}/signup`, {
      headers: {
        "Content-Type": "application/json",
      },
      method: "POST",
      body: JSON.stringify(data),
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        message: body.message || "Failed to sign up patient. ",
      };
    }

    return {
      success: true,
      data: body,
      message: body.message || "Paient sign up successfully. ",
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

export async function patientLogin(data) {
  try {
    const response = await fetch(`${PATIENT_API}/login`, {
      headers: {
        "Content-Type": "application/json",
      },
      method: "POST",
      body: JSON.stringify(data),
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        message: body.message || "Failed to login patient. ",
      };
    }

    return { success: true, data: body, message: body.message || "Patient " };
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

export async function getPatientData(token) {
  try {
    const tokenCheckRes = tokenCheck(token);

    if (!tokenCheckRes.success) {
      return tokenCheckRes;
    }

    const response = await fetch(`${PATIENT_API}/getdata`, {
      headers: { Authorization: `Bearer ${token}` },
      method: "GET",
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        message: body.message || "Failed to get patient. ",
      };
    }

    return {
      success: true,
      data: body.res,
      message: body.message || "Get patient data successfully",
    };
  } catch (error) {
    console.error(error);
    return {
      success: false,
      message:
        `${error.name}: ${error.message}` ||
        "Something went wrong. Please try again in a few moments. ",
    };
  }
}

export async function getPatientAppointments(id, token, user) {
  try {
    const tokenCheckRes = tokenCheck(token);

    if (!tokenCheckRes.success) {
      return tokenCheckRes;
    }

    if (!id) {
      return { success: false, message: "Missing ID. " };
    }

    if (!user) {
      return { success: false, message: "Missing user. " };
    }

    const response = await fetch(`${PATIENT_API}/${id}/appointments`, {
      headers: { Authorization: `Bearer ${token}`, "user-type": user },
      method: "GET",
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        message: body.message || "Failed to get patient appointments. ",
      };
    }

    return {
      success: true,
      data: body.res,
      message: body.message || "Get patient appointment successfully. ",
    };
  } catch (error) {
    console.error(error);
    return {
      success: false,
      message:
        `${error.name}: ${error.message}` ||
        "Something went wrong. Please try again in a few moments. ",
    };
  }
}

export async function filterAppointments(condition, name, token) {
  try {
    const url = new URL(`${PATIENT_API}/filter`);

    if (condition) {
      url.searchParams.set("condition", condition);
    }

    if (name) {
      url.searchParams.set("name", name);
    }

    const response = await fetch(url, {
      headers: { Authorization: `Bearer ${token}` },
      method: "GET",
    });

    const body = await parseJson(response);

    if (!response.ok) {
      return {
        success: false,
        message: body.message || "Failed to filter appointments. ",
      };
    }

    return {
      success: true,
      data: body.res,
      message: body.message || "Filter appointment successfully. ",
    };
  } catch (error) {
    console.error(error);
    return {
      success: false,
      message:
        `${error.name}: ${error.message}` ||
        "Something went wrong. Please try again in a few moments. ",
    };
  }
}
