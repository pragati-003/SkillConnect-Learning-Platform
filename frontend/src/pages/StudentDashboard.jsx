import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AlertBanner from '../components/AlertBanner';
import { extractErrorMessage, fetchCourses, fetchStudentEnrollments } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function StudentDashboard() {
  const { user, authHeader } = useAuth();
  const [courseCount, setCourseCount] = useState(0);
  const [enrollments, setEnrollments] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    async function loadDashboard() {
      setLoading(true);
      try {
        const [coursesData, enrollmentsData] = await Promise.all([
          fetchCourses(),
          fetchStudentEnrollments(user.id, authHeader),
        ]);
        if (!active) return;
        setCourseCount(coursesData.length);
        setEnrollments(enrollmentsData);
      } catch (err) {
        if (!active) return;
        setError(extractErrorMessage(err, 'Failed to load dashboard data.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadDashboard();
    return () => {
      active = false;
    };
  }, [user.id, authHeader]);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Welcome, {user.name}</h1>
          <p className="page-subtitle">Explore training courses and track your active enrollments.</p>
        </div>
        <div className="form-actions" style={{ marginTop: 0 }}>
          <Link to="/courses" className="btn btn-primary">
            Browse Courses
          </Link>
          <Link to="/my-enrollments" className="btn btn-outline">
            My Enrollments
          </Link>
        </div>
      </div>

      <AlertBanner type="error" message={error} onClose={() => setError('')} />

      <div className="grid-2" style={{ marginBottom: '24px' }}>
        <div className="card stat-card">
          <h3>Available Courses</h3>
          <div className="stat-value">{loading ? '...' : courseCount}</div>
        </div>
        <div className="card stat-card">
          <h3>My Active Enrollments</h3>
          <div className="stat-value">{loading ? '...' : enrollments.length}</div>
        </div>
      </div>

      <div className="card">
        <div className="page-header" style={{ marginBottom: '12px' }}>
          <h2 style={{ margin: 0, fontSize: '1.15rem' }}>Recent Enrollments</h2>
          <Link to="/my-enrollments">View all</Link>
        </div>

        {loading ? (
          <p className="page-subtitle">Loading your enrollments...</p>
        ) : enrollments.length === 0 ? (
          <div className="empty-state">
            <p>You have not enrolled in any courses yet.</p>
            <Link to="/courses" className="btn btn-primary btn-sm">
              Explore Courses
            </Link>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>Course</th>
                  <th>Category</th>
                  <th>Trainer</th>
                  <th>Enrolled On</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {enrollments.slice(0, 5).map((item) => (
                  <tr key={item.id}>
                    <td>
                      <Link to={`/courses/${item.courseId}`}>{item.courseTitle}</Link>
                    </td>
                    <td>{item.courseCategory}</td>
                    <td>{item.trainer}</td>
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
