import React, { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import AlertBanner from '../components/AlertBanner';
import { deleteCourse, extractErrorMessage, fetchCourses } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function AdminDashboard() {
  const { authHeader } = useAuth();
  const location = useLocation();

  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [deletingId, setDeletingId] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(location.state?.message || '');

  const loadCourses = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await fetchCourses();
      setCourses(data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to load courses.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadCourses();
  }, []);

  const handleDelete = async (course) => {
    const confirmed = window.confirm(`Are you sure you want to delete "${course.title}"?`);
    if (!confirmed) return;

    setDeletingId(course.id);
    setError('');
    setSuccess('');
    try {
      await deleteCourse(course.id, authHeader);
      setCourses((prev) => prev.filter((item) => item.id !== course.id));
      setSuccess(`Deleted course "${course.title}".`);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to delete course.'));
    } finally {
      setDeletingId(null);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Admin Dashboard</h1>
          <p className="page-subtitle">Add, update, view, and remove training courses.</p>
        </div>
        <Link to="/admin/courses/new" className="btn btn-primary">
          + Add New Course
        </Link>
      </div>

      <AlertBanner type="success" message={success} onClose={() => setSuccess('')} />
      <AlertBanner type="error" message={error} onClose={() => setError('')} />

      <div className="grid-2" style={{ marginBottom: '22px' }}>
        <div className="card stat-card">
          <h3>Total Courses</h3>
          <div className="stat-value">{loading ? '...' : courses.length}</div>
        </div>
        <div className="card stat-card">
          <h3>Active Categories</h3>
          <div className="stat-value">
            {loading ? '...' : new Set(courses.map((c) => c.category)).size}
          </div>
        </div>
      </div>

      <div className="card">
        <h2 style={{ marginTop: 0, fontSize: '1.15rem' }}>All Courses</h2>

        {loading ? (
          <p className="page-subtitle">Loading courses...</p>
        ) : courses.length === 0 ? (
          <div className="empty-state">
            <p>No courses available yet.</p>
            <Link to="/admin/courses/new" className="btn btn-primary btn-sm">
              Add First Course
            </Link>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Title</th>
                  <th>Category</th>
                  <th>Trainer</th>
                  <th>Duration</th>
                  <th>Fee</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {courses.map((course) => (
                  <tr key={course.id}>
                    <td>#{course.id}</td>
                    <td>
                      <Link to={`/courses/${course.id}`}>{course.title}</Link>
                    </td>
                    <td>{course.category}</td>
                    <td>{course.trainer}</td>
                    <td>{course.duration}</td>
                    <td>Rs. {Number(course.fee).toLocaleString('en-IN')}</td>
                    <td>
                      <div className="table-actions">
                        <Link
                          to={`/admin/courses/edit/${course.id}`}
                          className="btn btn-outline btn-sm"
                        >
                          Edit
                        </Link>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          disabled={deletingId === course.id}
                          onClick={() => handleDelete(course)}
                        >
                          {deletingId === course.id ? 'Deleting...' : 'Delete'}
                        </button>
                      </div>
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
