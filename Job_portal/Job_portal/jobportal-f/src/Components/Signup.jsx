import React, { useState } from "react";
import axios from "axios";

function ResumeUpload() {
  const [resume, setResume] = useState(null);
  const [parsedData, setParsedData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleFileChange = (event) => {
    const file = event.target.files[0];
    if (file && file.type === "application/pdf") {
      setResume(file);
      setParsedData(null); // reset previous data
      setError("");
    } else {
      alert("Please upload a PDF file.");
    }
  };

  const handleUpload = async () => {
    if (!resume) {
      alert("Upload a file first");
      return;
    }

    setLoading(true);
    setError("");

    try {
      const formData = new FormData();
      formData.append("file", resume);

      const res = await axios.post("http://localhost:8080/api/parse-resume", formData, {
        headers: {
          "Content-Type": "multipart/form-data"
        }
      });

      setParsedData(res.data);
    } catch (err) {
      console.error("Upload error:", err);
      setError("Failed to upload and parse the resume.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: "600px", margin: "20px auto", fontFamily: "Arial" }}>
      <h2>Upload Your Resume (PDF Only)</h2>
      <input type="file" accept="application/pdf" onChange={handleFileChange} />
      {resume && (
        <div style={{ marginTop: "10px" }}>
          <p><strong>File Name:</strong> {resume.name}</p>
          <p><strong>Size:</strong> {(resume.size / 1024).toFixed(2)} KB</p>
        </div>
      )}
      <button
        onClick={handleUpload}
        disabled={loading}
        style={{
          marginTop: "10px",
          padding: "10px 20px",
          backgroundColor: "#007bff",
          color: "#fff",
          border: "none",
          borderRadius: "5px",
          cursor: "pointer"
        }}
      >
        {loading ? "Uploading..." : "Upload & Parse"}
      </button>

      {error && <p style={{ color: "red" }}>{error}</p>}

      {parsedData && (
        <div
          style={{
            marginTop: "20px",
            padding: "15px",
            border: "1px solid #ccc",
            borderRadius: "8px",
            backgroundColor: "#f9f9f9"
          }}
        >
          <h3>Extracted Resume Data</h3>
          <p><strong>Name:</strong> {parsedData.name}</p>
          <p><strong>Email:</strong> {parsedData.email}</p>
          <p><strong>Phone:</strong> {parsedData.phone}</p>
          <p><strong>Location:</strong> {parsedData.location}</p>
          <h4>Skills:</h4>
          <ul>
            {parsedData.skills && parsedData.skills.map((skill, index) => (
              <li key={index}>{skill}</li>
            ))}
          </ul>
          <h4>Social Links:</h4>
          {parsedData.social_links && (
            <ul>
              {Object.entries(parsedData.social_links).map(([key, value]) => (
                <li key={key}>
                  <strong>{key}:</strong> <a href={value} target="_blank" rel="noopener noreferrer">{value}</a>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}
    </div>
  );
}

export default ResumeUpload;
