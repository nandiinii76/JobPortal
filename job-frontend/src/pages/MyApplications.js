
import { useCallback, useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import API from "../services/api";

function MyApplications() {

    const navigate = useNavigate();

    const [applications, setApplications] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [search, setSearch] = useState("");
    const [statusFilter, setStatusFilter] = useState("ALL");
    const [refreshing, setRefreshing] = useState(false);

    // ==========================================
    // LOGOUT
    // ==========================================

    const logout = useCallback(() => {

        localStorage.removeItem("token");
        localStorage.removeItem("userId");
        localStorage.removeItem("role");
        localStorage.removeItem("user");

        window.dispatchEvent(new Event("authChanged"));

        navigate("/login");

    }, [navigate]);

    // ==========================================
    // ERROR MESSAGE
    // ==========================================

    const getErrorMessage = (err, fallback) => {

        const data = err?.response?.data;

        if (typeof data === "string" && data.trim()) {
            return data;
        }

        if (data?.message) {
            return data.message;
        }

        if (data?.error) {
            return data.error;
        }

        return fallback;
    };

    // ==========================================
    // LOAD APPLICATIONS
    // ==========================================

    const loadApplications = useCallback(async (isRefresh = false) => {

        try {

            if (isRefresh) {
                setRefreshing(true);
            } else {
                setLoading(true);
            }

            setError("");

            const token = localStorage.getItem("token");

            if (!token) {
                navigate("/login");
                return;
            }

            const response = await API.get("/applications/my");

            setApplications(
                Array.isArray(response.data)
                    ? response.data
                    : []
            );

        } catch (err) {

            console.error("LOAD APPLICATIONS ERROR:", err);

            if (err.response?.status === 401) {
                logout();
                return;
            }

            if (err.response?.status === 403) {
                setError("You are not authorized to view your applications.");
                return;
            }

            setError(
                getErrorMessage(err, "Failed to load your applications.")
            );

        } finally {

            setLoading(false);
            setRefreshing(false);

        }

    }, [navigate, logout]);

    useEffect(() => {
        loadApplications();
    }, [loadApplications]);

    // ==========================================
    // APPLICATION HELPERS
    // ==========================================

    const getJobId = (application) => (
        application.jobId ?? application.job?.id
    );

    const getJobTitle = (application) => (
        application.jobTitle ??
        application.job?.title ??
        "Job Title Not Available"
    );

    const getCompany = (application) => (
        application.company ??
        application.job?.company ??
        "N/A"
    );

    const getStatus = (application) => (
        (application.status || "UNKNOWN").toUpperCase()
    );

    const getStatusClass = (status) => {

        switch (status?.toUpperCase()) {

            case "APPLIED":
                return "bg-blue-100 text-blue-700";

            case "SHORTLISTED":
                return "bg-yellow-100 text-yellow-700";

            case "INTERVIEW":
                return "bg-purple-100 text-purple-700";

            case "HIRED":
                return "bg-green-100 text-green-700";

            case "REJECTED":
                return "bg-red-100 text-red-700";

            default:
                return "bg-gray-100 text-gray-700";
        }
    };

    const formatDate = (date) => {

        if (!date) return "N/A";

        const parsedDate = new Date(date);

        if (Number.isNaN(parsedDate.getTime())) {
            return "N/A";
        }

        return parsedDate.toLocaleDateString("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric"
        });
    };

    // ==========================================
    // APPLICATION STATISTICS
    // ==========================================

    const statistics = useMemo(() => {

        const counts = {
            ALL: applications.length,
            APPLIED: 0,
            SHORTLISTED: 0,
            INTERVIEW: 0,
            HIRED: 0,
            REJECTED: 0
        };

        applications.forEach(application => {

            const status = getStatus(application);

            if (Object.prototype.hasOwnProperty.call(counts, status)) {
                counts[status]++;
            }

        });

        return counts;

    }, [applications]);

    // ==========================================
    // SEARCH AND FILTER
    // ==========================================

    const filteredApplications = useMemo(() => {

        return applications.filter(application => {

            const matchesSearch =
                getJobTitle(application)
                    .toLowerCase()
                    .includes(search.toLowerCase()) ||
                getCompany(application)
                    .toLowerCase()
                    .includes(search.toLowerCase());

            const matchesStatus =
                statusFilter === "ALL" ||
                getStatus(application) === statusFilter;

            return matchesSearch && matchesStatus;

        });

    }, [applications, search, statusFilter]);

    // ==========================================
    // VIEW JOB
    // ==========================================

    const viewJob = (jobId) => {

        if (!jobId) return;

        navigate(`/jobs/${jobId}`);

    };

    // ==========================================
    // LOADING
    // ==========================================

    if (loading) {

        return (

            <div className="min-h-screen bg-gray-100 flex items-center justify-center">

                <div className="text-center">
                    <div className="text-4xl mb-4">⏳</div>

                    <p className="text-lg text-gray-600">
                        Loading your applications...
                    </p>
                </div>

            </div>
        );
    }

    // ==========================================
    // PAGE
    // ==========================================

    return (

        <div className="min-h-screen bg-gray-100 py-10">

            <div className="max-w-7xl mx-auto px-4">

                {/* HEADER */}

                <div className="flex flex-wrap justify-between items-center gap-4 mb-8">

                    <div>

                        <h1 className="text-4xl font-bold text-gray-800">
                            My Applications
                        </h1>

                        <p className="text-gray-600 mt-2">
                            Track and manage your job applications.
                        </p>

                    </div>

                    <div className="flex gap-3">

                        <button
                            type="button"
                            onClick={() => loadApplications(true)}
                            disabled={refreshing}
                            className="bg-gray-700 hover:bg-gray-800 disabled:bg-gray-400 text-white px-5 py-3 rounded-lg"
                        >
                            {refreshing ? "Refreshing..." : "↻ Refresh"}
                        </button>

                        <button
                            type="button"
                            onClick={() => navigate("/jobs")}
                            className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-3 rounded-lg"
                        >
                            Browse Jobs
                        </button>

                    </div>

                </div>

                {/* ERROR */}

                {error && (

                    <div className="bg-red-50 border border-red-200 text-red-700 rounded-lg p-5 mb-6">

                        <p className="font-semibold">{error}</p>

                        <button
                            type="button"
                            onClick={() => loadApplications()}
                            className="mt-3 bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded"
                        >
                            Try Again
                        </button>

                    </div>
                )}

                {!error && (

                    <>

                        {/* STATISTICS */}

                        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4 mb-8">

                            {[
                                { label: "Total", value: statistics.ALL, color: "text-gray-800" },
                                { label: "Applied", value: statistics.APPLIED, color: "text-blue-600" },
                                { label: "Shortlisted", value: statistics.SHORTLISTED, color: "text-yellow-600" },
                                { label: "Interview", value: statistics.INTERVIEW, color: "text-purple-600" },
                                { label: "Hired", value: statistics.HIRED, color: "text-green-600" },
                                { label: "Rejected", value: statistics.REJECTED, color: "text-red-600" }
                            ].map(item => (

                                <div
                                    key={item.label}
                                    className="bg-white rounded-xl shadow p-5"
                                >

                                    <p className="text-gray-500 text-sm">
                                        {item.label}
                                    </p>

                                    <h2 className={`text-3xl font-bold mt-2 ${item.color}`}>
                                        {item.value}
                                    </h2>

                                </div>

                            ))}

                        </div>

                        {/* SEARCH AND FILTER */}

                        <div className="bg-white rounded-xl shadow p-5 mb-8">

                            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">

                                <input
                                    type="text"
                                    value={search}
                                    onChange={e => setSearch(e.target.value)}
                                    placeholder="Search by job title or company..."
                                    className="border border-gray-300 rounded-lg px-4 py-3 w-full"
                                />

                                <select
                                    value={statusFilter}
                                    onChange={e => setStatusFilter(e.target.value)}
                                    className="border border-gray-300 rounded-lg px-4 py-3 bg-white w-full"
                                >

                                    <option value="ALL">All Applications</option>
                                    <option value="APPLIED">Applied</option>
                                    <option value="SHORTLISTED">Shortlisted</option>
                                    <option value="INTERVIEW">Interview</option>
                                    <option value="HIRED">Hired</option>
                                    <option value="REJECTED">Rejected</option>

                                </select>

                            </div>

                        </div>

                        {/* NO APPLICATIONS */}

                        {applications.length === 0 && (

                            <div className="bg-white rounded-xl shadow-lg p-12 text-center">

                                <div className="text-6xl mb-5">📄</div>

                                <h2 className="text-2xl font-bold text-gray-800">
                                    No Applications Yet
                                </h2>

                                <p className="text-gray-600 mt-3">
                                    You haven't applied for any jobs yet.
                                </p>

                                <button
                                    type="button"
                                    onClick={() => navigate("/jobs")}
                                    className="mt-6 bg-blue-600 hover:bg-blue-700 text-white px-6 py-3 rounded-lg"
                                >
                                    Find Jobs
                                </button>

                            </div>
                        )}

                        {/* FILTERED RESULTS */}

                        {applications.length > 0 && filteredApplications.length === 0 && (

                            <div className="bg-white rounded-xl shadow p-10 text-center">

                                <div className="text-5xl mb-4">🔎</div>

                                <h2 className="text-xl font-bold text-gray-800">
                                    No Matching Applications
                                </h2>

                                <p className="text-gray-500 mt-2">
                                    Try another search term or status filter.
                                </p>

                            </div>
                        )}

                        {/* APPLICATION LIST */}

                        {filteredApplications.length > 0 && (

                            <div className="space-y-6">

                                {filteredApplications.map(application => {

                                    const jobId = getJobId(application);
                                    const status = getStatus(application);

                                    return (

                                        <div
                                            key={application.id}
                                            className="bg-white rounded-xl shadow-lg p-6 hover:shadow-xl transition"
                                        >

                                            <div className="flex flex-col md:flex-row md:justify-between md:items-start gap-5">

                                                <div className="flex-1">

                                                    <h2 className="text-2xl font-bold text-blue-600">
                                                        {getJobTitle(application)}
                                                    </h2>

                                                    <p className="text-lg text-gray-700 mt-2">
                                                        <strong>Company:</strong>{" "}
                                                        {getCompany(application)}
                                                    </p>

                                                    <p className="text-gray-500 mt-2">
                                                        Applied on{" "}
                                                        <strong>
                                                            {formatDate(application.createdAt)}
                                                        </strong>
                                                    </p>

                                                    {application.location && (
                                                        <p className="text-gray-500 mt-2">
                                                            📍 {application.location}
                                                        </p>
                                                    )}

                                                    {application.updatedAt && (
                                                        <p className="text-gray-500 mt-1">
                                                            Last updated:{" "}
                                                            {formatDate(application.updatedAt)}
                                                        </p>
                                                    )}

                                                </div>

                                                <div>

                                                    <span className={`inline-block px-4 py-2 rounded-full font-semibold ${getStatusClass(status)}`}>
                                                        {status}
                                                    </span>

                                                </div>

                                            </div>

                                            <div className="flex flex-wrap gap-3 mt-6">

                                                {jobId && (

                                                    <button
                                                        type="button"
                                                        onClick={() => viewJob(jobId)}
                                                        className="bg-blue-600 hover:bg-blue-700 text-white px-5 py-2 rounded-lg"
                                                    >
                                                        View Job
                                                    </button>

                                                )}

                                            </div>

                                        </div>

                                    );

                                })}

                            </div>
                        )}

                    </>
                )}

            </div>

        </div>
    );
}

export default MyApplications;
