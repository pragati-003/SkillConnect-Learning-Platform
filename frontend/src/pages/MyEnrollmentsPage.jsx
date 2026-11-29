import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AlertBanner from '../components/AlertBanner';
import { extractErrorMessage, fetchStudentEnrollments } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function MyEnrollmentsPage() {
  const { user, authHeader } = useAuth();
  const [enrollments, setEnrollments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function loadEnrollments() {
      setLoading(true);
      setError('');
      try {
        const data = await fetchStudentEnrollments(user.id, authHeader);
        if (!active) return;
        setEnrollments(data);
      } catch (err) {
        if (!active) return;
        setError(extractErrorMessage(err, 'Failed to load enrollments.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadEnrollments();
    return () => {
      active = false;
    };
  }, [user.id, authHeader]);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">My Enrollments</h1>
          <p className="page-subtitle">All training courses you are currently enrolled in.</p>
        </div>
        <Link to="/courses" className="btn btn-primary">
          Browse More Courses
        </Link>
      </div>

      <AlertBanner type="error" message={error} onClose={() => setError('')} />

      <div className="card">
        {loading ? (
          <p className="page-subtitle">Loading your enrollments...</p>
        ) : enrollments.length === 0 ? (
          <div className="empty-state">
            <p>You have not enrolled in any courses yet.</p>
            <Link to="/courses" className="btn btn-primary btn-sm">
              View Available Courses
            </Link>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Enrollment ID</th>
                  <th>Course Title</th>
                  <th>Category</th>
                  <th>Trainer</th>
                  <th>Duration</th>
                  <th>Fee</th>
                  <th>Enrollment Date</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {enrollments.map((item) => (
                  <tr key={item.id}>
                    <td>#{item.id}</td>
                    <td>
                      <Link to={`/courses/${item.courseId}`}>{item.courseTitle}</Link>
                    </td>
                    <td>{item.courseCategory}</td>
                    <td>{item.trainer}</td>
                    <td>{item.courseDuration}</td>
                    <td>
                      {item.fee != null ? `Rs. ${Number(item.fee).toLocaleString('en-IN')}` : 'N/A'}
                    </td>
                    <td>{item.enrollmentDate}</td>
                    <td>
                      <span className="badge badge-success">{item.status}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
