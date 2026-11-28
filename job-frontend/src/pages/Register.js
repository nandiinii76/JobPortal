
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import API from "../services/api";

function Register() {
    const navigate = useNavigate();

    const [form, setForm] = useState({
        name: "",
        email: "",
        password: "",
        role: "ROLE_JOB_SEEKER",
        invitationCode: ""
    });

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    // =====================================================
    // HANDLE INPUT
    // =====================================================

    const handleChange = (e) => {
        const { name, value } = e.target;

        setForm((previous) => ({
            ...previous,
            [name]: name === "role" && value !== "ROLE_RECRUITER"
                ? ""
                : previous[name],
            ...(name === "role"
                ? { role: value }
                : { [name]: value })
        }));

        setError("");
    };

    // =====================================================
    // REGISTER
    // =====================================================

    const register = async (e) => {
        e.preventDefault();

        if (loading) {
            return;
        }

        setError("");

        // =================================================
        // FRONTEND VALIDATION
        // =================================================

        const name = form.name.trim();
        const email = form.email.trim().toLowerCase();
        const password = form.password;
        const invitationCode = form.invitationCode.trim();

        if (name.length < 2 || name.length > 100) {
            setError("Name must contain between 2 and 100 characters.");
            return;
        }

        if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            setError("Please enter a valid email address.");
            return;
        }

        if (password.length < 6 || password.length > 100) {
            setError("Password must contain between 6 and 100 characters.");
            return;
        }

        const allowedRoles = [
            "ROLE_JOB_SEEKER",
            "ROLE_EMPLOYER",
            "ROLE_RECRUITER"
        ];

        if (!allowedRoles.includes(form.role)) {
            setError("Please select a valid account type.");
            return;
        }

        if (form.role === "ROLE_RECRUITER") {
            if (!invitationCode) {
                setError("Company invitation code is required for recruiters.");
                return;
            }

            if (invitationCode.length > 128) {
                setError("Invitation code cannot exceed 128 characters.");
                return;
            }
        }

        setLoading(true);

        try {
            // =================================================
            // CLEAN REQUEST DATA
            // =================================================

            const requestData = {
                name,
                email,
                password,
                role: form.role
            };

            // Recruiters must provide a company invitation code.
            if (form.role === "ROLE_RECRUITER") {
                requestData.invitationCode = invitationCode;
            }

            // =================================================
            // API REQUEST
            // =================================================

            await API.post(
                "/users/register",
                requestData
            );

            // =================================================
            // SUCCESS
            // =================================================

            alert("Registration successful! Please login.");

            navigate("/login", { replace: true });

        } catch (err) {

            // =================================================
            // SERVER RESPONSE
            // =================================================

            if (err.response) {
                const status = err.response.status;

                const serverMessage =
                    err.response.data?.message ||
                    (
                        typeof err.response.data === "string"
                            ? err.response.data
                            : null
                    );

                if (status === 409) {
                    setError(
                        "An account with this email or information already exists."
                    );
                } else if (status === 400) {
                    setError(
                        serverMessage ||
                        "Please check your registration details and invitation code."
                    );
                } else if (status >= 500) {
                    setError(
                        "Server error. Please try again later."
                    );
                } else {
                    setError(
                        serverMessage ||
                        "Registration failed. Please try again."
                    );
                }

            }

            // =================================================
            // SERVER NOT REACHABLE
            // =================================================

            else if (err.request) {
                setError(
                    "Unable to connect to the server. " +
                    "Make sure Spring Boot is running on port 8080."
                );
            }

            // =================================================
            // OTHER ERROR
            // =================================================

            else {
                setError(
                    err.message ||
                    "Registration failed. Please try again."
                );
            }

        } finally {
            setLoading(false);
        }
    };

    // =====================================================
    // UI
    // =====================================================

    return (
        <div className="min-h-screen bg-gray-100 flex justify-center items-center">

            <div className="bg-white p-10 rounded-2xl shadow-lg w-full max-w-lg">

                <h1 className="text-4xl font-bold text-center mb-8">
                    Create Account
                </h1>

                {/* ERROR MESSAGE */}

                {error && (
                    <div
                        role="alert"
                        className="mb-5 p-3 rounded-lg bg-red-100 text-red-700 text-center"
                    >
                        {error}
                    </div>
                )}

                <form onSubmit={register}>

                    {/* NAME */}

                    <input
                        type="text"
                        name="name"
                        placeholder="Full Name"
                        value={form.name}
                        onChange={handleChange}
                        className="w-full border p-3 rounded-lg mb-4"
                        autoComplete="name"
                        required
                        minLength={2}
                        maxLength={100}
                        disabled={loading}
                    />

                    {/* EMAIL */}

                    <input
                        type="email"
                        name="email"
                        placeholder="Email"
                        value={form.email}
                        onChange={handleChange}
                        className="w-full border p-3 rounded-lg mb-4"
                        autoComplete="email"
                        required
                        maxLength={150}
                        disabled={loading}
                    />

                    {/* PASSWORD */}

                    <input
                        type="password"
                        name="password"
                        placeholder="Password"
                        value={form.password}
                        onChange={handleChange}
                        className="w-full border p-3 rounded-lg mb-4"
                        autoComplete="new-password"
                        required
                        minLength={6}
                        maxLength={100}
                        disabled={loading}
                    />

                    {/* ROLE */}

                    <select
                        name="role"
                        value={form.role}
                        onChange={handleChange}
                        className="w-full border p-3 rounded-lg mb-4"
                        required
                        disabled={loading}
                    >
                        <option value="ROLE_JOB_SEEKER">
                            Job Seeker
                        </option>

                        <option value="ROLE_EMPLOYER">
                            Employer
                        </option>

                        <option value="ROLE_RECRUITER">
                            Recruiter
                        </option>
                    </select>

                    {/* COMPANY INVITATION CODE */}

                    {form.role === "ROLE_RECRUITER" && (
                        <div className="mb-6">

                            <label
                                htmlFor="invitationCode"
                                className="block text-sm font-semibold text-gray-700 mb-2"
                            >
                                Company Invitation Code
                            </label>

                            <input
                                type="text"
                                id="invitationCode"
                                name="invitationCode"
                                placeholder="Enter company invitation code"
                                value={form.invitationCode}
                                onChange={handleChange}
                                className="w-full border p-3 rounded-lg"
                                autoComplete="off"
                                maxLength={128}
                                required
                                disabled={loading}
                            />

                            <p className="text-sm text-gray-500 mt-2">
                                Ask your employer for the company's invitation code.
                            </p>

                        </div>
                    )}

                    {/* REGISTER BUTTON */}

                    <button
                        type="submit"
                        disabled={loading}
                        className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white py-3 rounded-lg"
                    >
                        {loading
                            ? "Creating Account..."
                            : "Register"}
                    </button>

                </form>

                <p className="text-center mt-5">
                    Already have an account?{" "}

                    <Link
                        to="/login"
                        className="text-blue-600 font-semibold"
                    >
                        Login
                    </Link>
                </p>

            </div>

        </div>
    );
}

export default Register;
