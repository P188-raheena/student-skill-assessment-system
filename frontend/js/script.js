const API = "https://student-skill-assessment-system-fcqe.onrender.com/api/auth";

const loginTab = document.getElementById("loginTab");
const registerTab = document.getElementById("registerTab");

const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");

let emailVerified = false;

// TAB SWITCHING
loginTab.addEventListener("click", () => {
    loginTab.classList.add("active");
    registerTab.classList.remove("active");
    loginForm.classList.remove("hidden");
    registerForm.classList.add("hidden");
});

registerTab.addEventListener("click", () => {
    registerTab.classList.add("active");
    loginTab.classList.remove("active");
    loginForm.classList.add("hidden");
    registerForm.classList.remove("hidden");
});

// SEND OTP
const verificationMessage =
    document.getElementById("verificationMessage");

document.getElementById("sendCodeButton")
    .addEventListener("click", async () => {

        const email =
            document.getElementById("registerEmail").value.trim();

        if (!email) {
            verificationMessage.textContent =
                "Enter your email address.";
            return;
        }

        emailVerified = false;

        try {
            const response = await fetch(`${API}/send-otp`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email })
            });

            verificationMessage.textContent =
                await response.text();

            verificationMessage.style.color =
                response.ok ? "green" : "red";

        } catch (error) {
            verificationMessage.textContent =
                "Cannot connect to backend.";
            console.error(error);
        }
    });

// VERIFY OTP
document.getElementById("verifyButton")
    .addEventListener("click", async () => {

        const email =
            document.getElementById("registerEmail").value.trim();

        const otp =
            document.getElementById("verificationCode").value.trim();

        if (!email || !otp) {
            verificationMessage.textContent =
                "Enter email and OTP.";
            return;
        }

        try {
            const response = await fetch(`${API}/verify-otp`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, otp })
            });

            const message = await response.text();

            emailVerified = response.ok;

            verificationMessage.textContent = message;
            verificationMessage.style.color =
                response.ok ? "green" : "red";

        } catch (error) {
            emailVerified = false;
            console.error(error);
        }
    });

// REGISTER STUDENT
document.getElementById("registerFormElement")
    .addEventListener("submit", async (event) => {

        event.preventDefault();

        const name =
            document.getElementById("fullName").value.trim();

        const phone =
            document.getElementById("phoneNumber").value.trim();

        const email =
            document.getElementById("registerEmail").value.trim();

        const password =
            document.getElementById("registerPassword").value;

        const confirmPassword =
            document.getElementById("confirmPassword").value;

        if (!emailVerified) {
            alert("Please verify your email first.");
            return;
        }

        if (password !== confirmPassword) {
            alert("Passwords do not match.");
            return;
        }

        try {
            const response = await fetch(`${API}/register`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    name,
                    phone,
                    email,
                    password,
                    confirmPassword
                })
            });

            const data = await response.json();

            if (response.ok) {
                alert("Account created successfully!");

                emailVerified = false;

                document.getElementById("registerFormElement").reset();

                loginTab.click();
            } else {
                alert(data.message || JSON.stringify(data));
            }

        } catch (error) {
            alert("Registration failed. Check backend.");
            console.error(error);
        }
    });

// LOGIN STUDENT
document.getElementById("loginFormElement")
    .addEventListener("submit", async (event) => {

        event.preventDefault();

        const email =
            document.getElementById("loginEmail").value.trim();

        const password =
            document.getElementById("loginPassword").value;

        try {
            const response = await fetch(`${API}/login`, {
                method: "POST",
                credentials: "include",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password })
            });

            const data = await response.json();

            if (response.ok) {
                alert("Login successful!");

                window.location.href = "pages/dashboard.html";
            } else {
                alert(data.message || "Invalid email or password.");
            }

        } catch (error) {
            alert("Cannot connect to backend.");
            console.error(error);
        }
    });
