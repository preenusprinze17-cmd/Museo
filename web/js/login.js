/**
 * Museo - Login
 * Client-side validation and server-side authentication.
 */

document.addEventListener("DOMContentLoaded", function () {
    const form = document.getElementById("loginForm");
    const messageEl = document.getElementById("message");
    const submitButton = form.querySelector('button[type="submit"]');

    addPasswordToggles();

    form.addEventListener("submit", async function (event) {
        event.preventDefault();
        clearErrors();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        let valid = true;

        const emailRegex =
            /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

        if (!email) {
            showError("email", "Email cannot be empty.");
            valid = false;
        } else if (!emailRegex.test(email)) {
            showError("email", "Please enter a valid email address.");
            valid = false;
        }

        if (!password.trim()) {
            showError("password", "Password cannot be empty.");
            valid = false;
        }

        if (!valid) {
            showMessage(
                "Please correct the highlighted fields.",
                "error"
            );
            return;
        }

        submitButton.disabled = true;
        submitButton.textContent = "Logging in...";
        showMessage("Checking your details...", "info");

        try {
            const response = await fetch("login", {
                method: "POST",
                headers: {
                    "Content-Type":
                        "application/x-www-form-urlencoded;charset=UTF-8",
                    "Accept": "application/json"
                },
                credentials: "same-origin",
                body: new URLSearchParams({
                    email: email,
                    password: password
                }).toString()
            });

            const contentType =
                response.headers.get("content-type") || "";

            if (!contentType.includes("application/json")) {
                throw new Error(
                    "The server did not return JSON. Check LoginServlet and Tomcat."
                );
            }

            const result = await response.json();

            if (response.ok && result.ok === true && result.redirect) {
                showMessage(
                    result.message || "Login successful. Redirecting...",
                    "success"
                );

                window.location.assign(result.redirect);
                return;
            }

            showMessage(
                result.message || "Login failed. Check your email and password.",
                "error"
            );
        } catch (error) {
            console.error("Login error:", error);

            showMessage(
                error.message ||
                "Cannot connect to Museo. Make sure Tomcat is running.",
                "error"
            );
        } finally {
            submitButton.disabled = false;
            submitButton.textContent = "Log in";
        }
    });

    function showError(fieldId, message) {
        const field = document.getElementById(fieldId);
        field.classList.add("input-error");

        let errorEl = document.getElementById(fieldId + "Error");

        if (!errorEl) {
            errorEl = document.createElement("div");
            errorEl.id = fieldId + "Error";
            errorEl.className = "field-error";

            const anchor =
                field.closest(".password-field") || field;

            anchor.insertAdjacentElement("afterend", errorEl);
        }

        errorEl.textContent = message;
    }

    function clearErrors() {
        form.querySelectorAll("input").forEach(function (input) {
            input.classList.remove("input-error");
        });

        form.querySelectorAll(".field-error").forEach(function (element) {
            element.remove();
        });

        messageEl.textContent = "";
        messageEl.className = "message";
    }

    function showMessage(message, type) {
        messageEl.textContent = message;
        messageEl.className = "message " + type;
    }

    function addPasswordToggles() {
        form.querySelectorAll('input[type="password"]').forEach(function (input) {
            if (input.parentElement.classList.contains("password-field")) {
                return;
            }

            const wrapper = document.createElement("div");
            wrapper.className = "password-field";

            input.parentNode.insertBefore(wrapper, input);
            wrapper.appendChild(input);

            const toggle = document.createElement("button");
            toggle.type = "button";
            toggle.className = "toggle-password";
            toggle.textContent = "Show";
            toggle.setAttribute("aria-label", "Show password");

            toggle.addEventListener("click", function () {
                const hidden = input.type === "password";

                input.type = hidden ? "text" : "password";
                toggle.textContent = hidden ? "Hide" : "Show";
                toggle.setAttribute(
                    "aria-label",
                    hidden ? "Hide password" : "Show password"
                );
            });

            wrapper.appendChild(toggle);
        });
    }
});