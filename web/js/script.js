/**
 * script.js
 * Phase 3 - Web Interface and Client Interaction
 * Museo - Registration Form (client-side validation)
 *
 * What this file does:
 *  - checks username, email, phone, password and confirm password
 *  - shows ALL errors together (not just the first one)
 *  - builds a JSON representation of the form data
 *  - adds a Show/Hide button to the password fields
 *
 * NOTE: This is only CLIENT-SIDE validation (runs in the browser).
 * Real checking and saving happens on the server in Phase 4.
 */

// Add the Show/Hide buttons as soon as the page loads
addPasswordToggles();

document.getElementById("registrationForm").addEventListener("submit", async function (e) {
    e.preventDefault();   // stop the page from reloading

    // Clear previous errors
    clearErrors();

    const username = document.getElementById("username").value.trim();
    const email = document.getElementById("email").value.trim();
    const phone = document.getElementById("phone").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    let isValid = true;

    // ---- Name validation (same rules as the Java User class) ----
    if (username === "") {
        showError("username", "Name cannot be empty.");
        isValid = false;
    } else if (!/^[a-zA-Z ]+$/.test(username)) {
        showError("username", "Name must contain only letters.");
        isValid = false;
    }

    // ---- Email validation ----
    const emailRegex = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
    if (email === "") {
        showError("email", "Email cannot be empty.");
        isValid = false;
    } else if (!emailRegex.test(email)) {
        showError("email", "Please enter a valid email address.");
        isValid = false;
    }

    // ---- Phone validation (NEW) ----
    if (phone === "") {
        showError("phone", "Phone number cannot be empty.");
        isValid = false;
    } else if (!/^[0-9]{10}$/.test(phone)) {
        showError("phone", "Phone number must be exactly 10 digits.");
        isValid = false;
    }

    // ---- Password validation ----
    if (password === "") {
        showError("password", "Password cannot be empty.");
        isValid = false;
    } else if (password.length < 6) {
        showError("password", "Password must be at least 6 characters.");
        isValid = false;
    }

    // ---- Confirm password validation ----
    if (confirmPassword === "") {
        showError("confirmPassword", "Please confirm your password.");
        isValid = false;
    } else if (password !== confirmPassword) {
        showError("confirmPassword", "Passwords do not match.");
        isValid = false;
    }

    const messageEl = document.getElementById("message");

    if (!isValid) {
        messageEl.textContent = "Please correct the highlighted fields.";
        messageEl.className = "error";
        return;
    }

    // ---- Build JSON representation of the user data ----
    const registrationData = {
        name: username,
        email: email,
        phone: phone,
        password: password
    };

    // The password is masked, so the real password is never printed anywhere
    console.log("Registration payload (JSON):",
        JSON.stringify(Object.assign({}, registrationData, { password: "********" })));
    showJsonPreview(registrationData);

    // In Phase 4, this is where you'd POST to a Servlet, e.g.:
    // fetch("RegisterServlet", {
    //     method: "POST",
    //     headers: { "Content-Type": "application/json" },
    //     body: JSON.stringify(registrationData)
    // })
    // .then(response => response.text())
    // .then(result => { ... })
    // .catch(error => { ... });

    const submitButton = document.querySelector(
    '#registrationForm button[type="submit"]'
);

submitButton.disabled = true;
submitButton.textContent = "Creating account...";

try {
    const response = await fetch("register", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8"
        },
        body: new URLSearchParams({
            name: username,
            email: email,
            phone: phone,
            password: password
        })
    });

    const result = await response.text();

    if (response.ok) {
        messageEl.textContent = result;
        messageEl.className = "success";
        document.getElementById("registrationForm").reset();
    } else {
        messageEl.textContent = result;
        messageEl.className = "error";
    }
} catch (error) {
    messageEl.textContent =
        "Cannot connect to the server. Please try again.";
    messageEl.className = "error";
} finally {
    submitButton.disabled = false;
    submitButton.textContent = "Create account";
}
});

// ---------- Helper functions ----------

function showError(fieldId, message) {
    const field = document.getElementById(fieldId);
    field.classList.add("input-error");

    let errorEl = document.getElementById(fieldId + "Error");
    if (!errorEl) {
        errorEl = document.createElement("div");
        errorEl.id = fieldId + "Error";
        errorEl.className = "field-error";

        // For password fields, put the error under the whole field (input + Show button)
        const anchor = field.closest(".password-field") || field;
        anchor.insertAdjacentElement("afterend", errorEl);
    }
    errorEl.textContent = message;
}

function clearErrors() {
    const inputs = document.querySelectorAll("form input");
    inputs.forEach(function (input) {
        input.classList.remove("input-error");
    });

    const errorDivs = document.querySelectorAll(".field-error");
    errorDivs.forEach(function (div) {
        div.textContent = "";
    });

    const messageEl = document.getElementById("message");
    messageEl.textContent = "";
    messageEl.className = "";

    const jsonBox = document.getElementById("jsonOutput");
    if (jsonBox) {
        jsonBox.textContent = "";
    }
}

// Shows the JSON on the page so it can be demonstrated.
// The password is hidden with stars on screen; the real data object keeps the real value.
function showJsonPreview(data) {
    const preview = Object.assign({}, data, { password: "********" });

    let box = document.getElementById("jsonOutput");
    if (!box) {
        box = document.createElement("pre");
        box.id = "jsonOutput";
        box.className = "json-output";
        document.getElementById("message").insertAdjacentElement("afterend", box);
    }
    box.textContent = JSON.stringify(preview, null, 2);
}

// Wraps every password input and adds a Show/Hide button next to it
function addPasswordToggles() {
    document.querySelectorAll('input[type="password"]').forEach(function (input) {
        const wrapper = document.createElement("div");
        wrapper.className = "password-field";
        input.parentNode.insertBefore(wrapper, input);
        wrapper.appendChild(input);

        const button = document.createElement("button");
        button.type = "button";   // "button" so it does not submit the form
        button.className = "toggle-password";
        button.textContent = "Show";
        button.setAttribute("aria-label", "Show password");

        button.addEventListener("click", function () {
            const isHidden = input.type === "password";
            input.type = isHidden ? "text" : "password";
            button.textContent = isHidden ? "Hide" : "Show";
            button.setAttribute("aria-label", isHidden ? "Hide password" : "Show password");
        });

        wrapper.appendChild(button);
    });
}