import { useEffect, useState } from "react";
import API from "../services/api";

const emptyCompany = {
    companyName: "",
    companyDescription: "",
    companyWebsite: "",
    companyLogo: "",
    companyAddress: "",
    contactNumber: ""
};

function EmployerProfile() {
    const role = (localStorage.getItem("role") || "").toUpperCase();
    const isEmployer = role === "ROLE_EMPLOYER" || role === "EMPLOYER";
    const isRecruiter = role === "ROLE_RECRUITER" || role === "RECRUITER";

    const [company, setCompany] = useState(null);
    const [formData, setFormData] = useState({ ...emptyCompany });

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [regenerating, setRegenerating] = useState(false);

    const [loadError, setLoadError] = useState("");
    const [invitationCode, setInvitationCode] = useState("");
    const [copyMessage, setCopyMessage] = useState("");

    useEffect(() => {
        loadProfile();
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    const loadProfile = async () => {
        setLoading(true);
        setLoadError("");
        setInvitationCode("");
        setCopyMessage("");

        try {
            const response = await API.get("/companies/my");

            setCompany(response.data);
            setFormData({
                companyName: response.data.companyName || "",
                companyDescription: response.data.companyDescription || "",
                companyWebsite: response.data.companyWebsite || "",
                companyLogo: response.data.companyLogo || "",
                companyAddress: response.data.companyAddress || "",
                contactNumber: response.data.contactNumber || ""
            });
        } catch (error) {
            console.error("Unable to load company profile:", error);

            const status = error.response?.status;

            if (status === 400 || status === 404) {
                setCompany(null);
                setFormData({ ...emptyCompany });
            } else {
                setLoadError(
                    error.response?.data?.message ||
                    "Unable to load the company profile. Please try again."
                );
            }
        } finally {
            setLoading(false);
        }
    };

    const handleChange = (event) => {
        const { name, value } = event.target;

        setFormData((previous) => ({
            ...previous,
            [name]: value
        }));
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        if (!isEmployer) {
            return;
        }

        setSaving(true);
        setLoadError("");
        setCopyMessage("");

        try {
            let response;

            if (company) {
                response = await API.put("/companies/my", formData);
                alert("Company profile updated successfully.");
            } else {
                response = await API.post("/companies", formData);

                if (response.data.invitationCode) {
                    setInvitationCode(response.data.invitationCode);
                }

                alert("Company created successfully.");
            }

            setCompany(response.data);

            setFormData({
                companyName: response.data.companyName || "",
                companyDescription: response.data.companyDescription || "",
                companyWebsite: response.data.companyWebsite || "",
                companyLogo: response.data.companyLogo || "",
                companyAddress: response.data.companyAddress || "",
                contactNumber: response.data.contactNumber || ""
            });
        } catch (error) {
            console.error("Unable to save company profile:", error);

            const message =
                error.response?.data?.message ||
                error.response?.data?.error ||
                "Unable to save the company profile. Please try again.";

            alert(message);
        } finally {
            setSaving(false);
        }
    };

    const regenerateInvitationCode = async () => {
        if (!isEmployer || !company) {
            return;
        }

        const confirmed = window.confirm(
            "Are you sure you want to regenerate the invitation code? The previous code will stop working."
        );

        if (!confirmed) {
            return;
        }

        setRegenerating(true);
        setCopyMessage("");

        try {
            const response = await API.post(
                "/companies/my/invitation-code/regenerate"
            );

            setInvitationCode(response.data.invitationCode || "");
            alert("Invitation code regenerated successfully.");
        } catch (error) {
            console.error("Unable to regenerate invitation code:", error);

            alert(
                error.response?.data?.message ||
                "Unable to regenerate the invitation code."
            );
        } finally {
            setRegenerating(false);
        }
    };

    const copyInvitationCode = async () => {
        if (!invitationCode) {
            return;
        }

        try {
            if (navigator.clipboard && window.isSecureContext) {
                await navigator.clipboard.writeText(invitationCode);
            } else {
                const textArea = document.createElement("textarea");
                textArea.value = invitationCode;
                textArea.style.position = "fixed";
                textArea.style.opacity = "0";

                document.body.appendChild(textArea);
                textArea.select();

                const copied = document.execCommand("copy");
                document.body.removeChild(textArea);

                if (!copied) {
                    throw new Error("Copy command was unsuccessful.");
                }
            }

            setCopyMessage("Invitation code copied!");
        } catch (error) {
            console.error("Unable to copy invitation code:", error);
            setCopyMessage("Unable to copy. Please copy the code manually.");
        }
    };

    const resetForm = () => {
        if (company) {
            setFormData({
                companyName: company.companyName || "",
                companyDescription: company.companyDescription || "",
                companyWebsite: company.companyWebsite || "",
                companyLogo: company.companyLogo || "",
                companyAddress: company.companyAddress || "",
                contactNumber: company.contactNumber || ""
            });
        } else {
            setFormData({ ...emptyCompany });
        }

        setCopyMessage("");
    };

    if (loading) {
        return (
            <div className="min-h-screen flex items-center justify-center bg-gray-100">
                <p className="text-lg text-gray-600">
                    Loading company profile...
                </p>
            </div>
        );
    }

    if (loadError) {
        return (
            <div className="min-h-screen bg-gray-100 flex items-center justify-center p-6">
                <div className="bg-white rounded-xl shadow-md p-8 max-w-lg w-full text-center">
                    <p className="text-red-600 mb-5">{loadError}</p>

                    <button
                        type="button"
                        onClick={loadProfile}
                        className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-3 rounded-lg font-semibold"
                    >
                        Try Again
                    </button>
                </div>
            </div>
        );
    }

    if (!isEmployer && !isRecruiter) {
        return (
            <div className="min-h-screen bg-gray-100 flex items-center justify-center p-6">
                <p className="text-red-600">
                    You are not authorized to view this page.
                </p>
            </div>
        );
    }

    if (!company && isRecruiter) {
        return (
            <div className="min-h-screen bg-gray-100 flex items-center justify-center p-6">
                <div className="bg-white rounded-xl shadow-md p-8 max-w-lg w-full text-center">
                    <h2 className="text-2xl font-bold text-gray-800 mb-3">
                        Company Profile
                    </h2>

                    <p className="text-gray-600">
                        You are not currently associated with a company.
                        Please contact your employer.
                    </p>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gray-100 py-10 px-4">
            <div className="max-w-4xl mx-auto bg-white rounded-xl shadow-md p-8">

                <div className="mb-8">
                    <h1 className="text-3xl font-bold text-blue-700">
                        Company Profile
                    </h1>

                    <p className="text-gray-500 mt-2">
                        {isEmployer
                            ? company
                                ? "Manage your company's information."
                                : "Create your company profile to get started."
                            : "View your associated company's information."}
                    </p>
                </div>

                {company && (
                    <div className="mb-6 bg-blue-50 border border-blue-200 rounded-lg p-4">
                        <p className="text-sm text-gray-600">
                            Company ID
                        </p>

                        <p className="text-lg font-semibold text-blue-800">
                            {company.companyId}
                        </p>
                    </div>
                )}

                <form onSubmit={handleSubmit}>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">

                        <div className="md:col-span-2">
                            <label className="block text-gray-700 font-semibold mb-2">
                                Company Name *
                            </label>

                            <input
                                type="text"
                                name="companyName"
                                value={formData.companyName}
                                onChange={handleChange}
                                required
                                minLength={2}
                                maxLength={150}
                                readOnly={isRecruiter}
                                placeholder="Enter company name"
                                className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 read-only:bg-gray-100"
                            />
                        </div>

                        <div className="md:col-span-2">
                            <label className="block text-gray-700 font-semibold mb-2">
                                Company Description
                            </label>

                            <textarea
                                name="companyDescription"
                                value={formData.companyDescription}
                                onChange={handleChange}
                                maxLength={2000}
                                rows={4}
                                readOnly={isRecruiter}
                                placeholder="Describe your company"
                                className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 read-only:bg-gray-100"
                            />
                        </div>

                        <div>
                            <label className="block text-gray-700 font-semibold mb-2">
                                Company Website
                            </label>

                            <input
                                type="url"
                                name="companyWebsite"
                                value={formData.companyWebsite}
                                onChange={handleChange}
                                maxLength={255}
                                readOnly={isRecruiter}
                                placeholder="https://example.com"
                                className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 read-only:bg-gray-100"
                            />
                        </div>

                        <div>
                            <label className="block text-gray-700 font-semibold mb-2">
                                Contact Number
                            </label>

                            <input
                                type="tel"
                                name="contactNumber"
                                value={formData.contactNumber}
                                onChange={handleChange}
                                maxLength={20}
                                readOnly={isRecruiter}
                                placeholder="Enter contact number"
                                className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 read-only:bg-gray-100"
                            />
                        </div>

                        <div className="md:col-span-2">
                            <label className="block text-gray-700 font-semibold mb-2">
                                Company Address
                            </label>

                            <input
                                type="text"
                                name="companyAddress"
                                value={formData.companyAddress}
                                onChange={handleChange}
                                maxLength={255}
                                readOnly={isRecruiter}
                                placeholder="Enter company address"
                                className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 read-only:bg-gray-100"
                            />
                        </div>

                        <div className="md:col-span-2">
                            <label className="block text-gray-700 font-semibold mb-2">
                                Company Logo URL
                            </label>

                            <input
                                type="url"
                                name="companyLogo"
                                value={formData.companyLogo}
                                onChange={handleChange}
                                maxLength={500}
                                readOnly={isRecruiter}
                                placeholder="Enter company logo URL"
                                className="w-full border border-gray-300 rounded-lg px-4 py-3 focus:outline-none focus:ring-2 focus:ring-blue-500 read-only:bg-gray-100"
                            />

                            {formData.companyLogo && (
                                <div className="mt-4">
                                    <p className="text-sm text-gray-600 mb-2">
                                        Logo Preview
                                    </p>

                                    <img
                                        src={formData.companyLogo}
                                        alt="Company Logo"
                                        className="h-24 w-24 object-contain border rounded-lg p-2"
                                        onError={(event) => {
                                            event.currentTarget.style.display =
                                                "none";
                                        }}
                                    />
                                </div>
                            )}
                        </div>
                    </div>

                    {isEmployer && (
                        <div className="flex flex-wrap gap-4 mt-8">
                            <button
                                type="submit"
                                disabled={saving}
                                className="bg-blue-600 hover:bg-blue-700 disabled:bg-blue-300 text-white px-10 py-3 rounded-lg font-semibold"
                            >
                                {saving
                                    ? "Saving..."
                                    : company
                                        ? "Update Company"
                                        : "Create Company"}
                            </button>

                            <button
                                type="button"
                                onClick={resetForm}
                                disabled={saving}
                                className="bg-gray-600 hover:bg-gray-700 text-white px-10 py-3 rounded-lg font-semibold"
                            >
                                Reset
                            </button>
                        </div>
                    )}
                </form>

                {isEmployer && company && (
                    <div className="mt-10 border-t pt-8">
                        <h2 className="text-xl font-bold text-gray-800 mb-3">
                            Recruiter Invitation
                        </h2>

                        <p className="text-gray-600 mb-5">
                            Share an invitation code with recruiters so they
                            can join your company during registration.
                        </p>

                        {invitationCode && (
                            <div className="bg-green-50 border border-green-200 rounded-lg p-4 mb-5">
                                <p className="text-sm font-semibold text-green-800 mb-2">
                                    Your invitation code
                                </p>

                                <div className="flex flex-col sm:flex-row gap-3">
                                    <input
                                        type="text"
                                        value={invitationCode}
                                        readOnly
                                        className="flex-1 bg-white border border-green-300 rounded-lg px-4 py-3 font-mono text-gray-800"
                                    />

                                    <button
                                        type="button"
                                        onClick={copyInvitationCode}
                                        className="bg-green-600 hover:bg-green-700 text-white px-6 py-3 rounded-lg font-semibold"
                                    >
                                        Copy Code
                                    </button>
                                </div>

                                {copyMessage && (
                                    <p className="text-sm text-green-700 mt-2">
                                        {copyMessage}
                                    </p>
                                )}

                                <p className="text-sm text-green-700 mt-3">
                                    Save this code securely. It will not be
                                    displayed again after leaving this page.
                                </p>
                            </div>
                        )}

                        <button
                            type="button"
                            onClick={regenerateInvitationCode}
                            disabled={regenerating}
                            className="bg-purple-600 hover:bg-purple-700 disabled:bg-purple-300 text-white px-6 py-3 rounded-lg font-semibold"
                        >
                            {regenerating
                                ? "Regenerating..."
                                : "Regenerate Invitation Code"}
                        </button>

                        {!invitationCode && (
                            <p className="text-sm text-gray-500 mt-3">
                                Regenerating creates a new code and
                                invalidates the previous one.
                            </p>
                        )}
                    </div>
                )}

                {isRecruiter && (
                    <div className="mt-8 border-t pt-6">
                        <p className="text-sm text-gray-500">
                            You are viewing this company profile as a recruiter.
                            Only the company owner can edit these details or
                            manage invitation codes.
                        </p>
                    </div>
                )}
            </div>
        </div>
    );
}

export default EmployerProfile;