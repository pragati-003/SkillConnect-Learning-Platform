import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import AlertBanner from '../components/AlertBanner';
import {
  enrollInCourse,
  extractErrorMessage,
  fetchCourseById,
  fetchStudentEnrollments,
} from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function CourseDetailsPage() {
  const { id } = useParams();
  const { user, authHeader } = useAuth();

  const [course, setCourse] = useState(null);
  const [alreadyEnrolled, setAlreadyEnrolled] = useState(false);
  const [loading, setLoading] = useState(true);
  const [enrolling, setEnrolling] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    let active = true;
    async function loadDetails() {
      setLoading(true);
      setError('');
      try {
        const courseData = await fetchCourseById(id);
        if (!active) return;
        setCourse(courseData);

        if (user?.role === 'STUDENT') {
          const enrollments = await fetchStudentEnrollments(user.id, authHeader);
          if (!active) return;
          setAlreadyEnrolled(enrollments.some((e) => Number(e.courseId) === Number(id)));
        }
      } catch (err) {
        if (!active) return;
        setError(extractErrorMessage(err, 'Failed to load course details.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadDetails();
    return () => {
      active = false;
    };
  }, [id, user?.id, user?.role, authHeader]);

  const handleEnroll = async () => {
    setEnrolling(true);
    setError('');
    setSuccess('');
    try {
      await enrollInCourse(user.id, course.id, authHeader);
      setAlreadyEnrolled(true);
      setSuccess(`Successfully enrolled in "${course.title}"!`);
    } catch (err) {
      setError(extractErrorMessage(err, 'Unable to complete enrollment.'));
    } finally {
      setEnrolling(false);
    }
  };

  if (loading) {
    return <div className="card">Loading course details...</div>;
  }

  if (!course) {
    return (
      <div className="card">
        <AlertBanner type="error" message={error || 'Course not found.'} />
        <Link to="/courses" className="btn btn-outline">
          Back to Courses
        </Link>
      </div>
    );
  }

  return (
    <div>
      <div style={{ marginBottom: '14px' }}>
        <Link to="/courses">&larr; Back to Course Catalog</Link>
      </div>

      <AlertBanner type="success" message={success} onClose={() => setSuccess('')} />
      <AlertBanner type="error" message={error} onClose={() => setError('')} />

      <div className="card">
        <div className="course-card-top" style={{ marginBottom: '10px' }}>
          <span className="badge">{course.category}</span>
          {alreadyEnrolled && <span className="badge badge-success">Already Enrolled</span>}
        </div>

        <h1 className="page-title">{course.title}</h1>
        <p style={{ color: '#475569', marginTop: '12px', marginBottom: '24px' }}>{course.description}</p>

        <div className="grid-2" style={{ marginBottom: '24px' }}>
          <div className="card" style={{ background: '#f8fafc', boxShadow: 'none' }}>
            <div><strong>Trainer:</strong> {course.trainer}</div>
            <div><strong>Duration:</strong> {course.duration}</div>
          </div>
          <div className="card" style={{ background: '#f8fafc', boxShadow: 'none' }}>
            <div><strong>Course ID:</strong> #{course.id}</div>
            <div><strong>Fee:</strong> Rs. {Number(course.fee).toLocaleString('en-IN')}</div>
          </div>
        </div>

        <div className="form-actions">
          {user?.role === 'STUDENT' && (
            alreadyEnrolled ? (
              <Link to="/my-enrollments" className="btn btn-primary">
                Go to My Enrollments
              </Link>
            ) : (
              <button
                type="button"
                className="btn btn-primary"
                onClick={handleEnroll}
                disabled={enrolling}
              >
                {enrolling ? 'Enrolling...' : 'Enroll in Course'}
              </button>
            )
          )}

          {user?.role === 'ADMIN' && (
            <Link to={`/admin/courses/edit/${course.id}`} className="btn btn-primary">
              Edit Course
            </Link>
          )}
        </div>
      </div>
    </div>
  );
}
