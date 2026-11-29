import React, { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import AlertBanner from '../components/AlertBanner';
import {
  createCourse,
  extractErrorMessage,
  fetchCourseById,
  updateCourse,
} from '../api/client';
import { useAuth } from '../context/AuthContext';

const INITIAL_FORM = {
  title: '',
  category: '',
  description: '',
  duration: '',
  trainer: '',
  fee: '',
};

export default function CourseFormPage() {
  const { id } = useParams();
  const isEditMode = Boolean(id);
  const navigate = useNavigate();
  const { authHeader } = useAuth();

  const [form, setForm] = useState(INITIAL_FORM);
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [loading, setLoading] = useState(isEditMode);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!isEditMode) {
      setForm(INITIAL_FORM);
      setLoading(false);
      return;
    }

    let active = true;
    async function loadCourse() {
      setLoading(true);
      try {
        const course = await fetchCourseById(id);
        if (!active) return;
        setForm({
          title: course.title || '',
          category: course.category || '',
          description: course.description || '',
          duration: course.duration || '',
          trainer: course.trainer || '',
          fee: course.fee != null ? String(course.fee) : '',
        });
      } catch (err) {
        if (!active) return;
        setServerError(extractErrorMessage(err, 'Failed to load course details.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    loadCourse();
    return () => {
      active = false;
    };
  }, [id, isEditMode]);

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const validate = () => {
    const next = {};
    if (!form.title.trim()) next.title = 'Course title is required';
    if (!form.category.trim()) next.category = 'Course category is required';
    if (!form.description.trim()) next.description = 'Course description is required';
    if (!form.duration.trim()) next.duration = 'Course duration is required';
    if (!form.trainer.trim()) next.trainer = 'Trainer name is required';

    if (form.fee === '' || form.fee === null) {
      next.fee = 'Course fee is required';
    } else if (Number.isNaN(Number(form.fee)) || Number(form.fee) < 0) {
      next.fee = 'Course fee must be a valid non-negative number';
    }

    setErrors(next);
    return Object.keys(next).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setServerError('');
    if (!validate()) return;

    const payload = {
      title: form.title.trim(),
      category: form.category.trim(),
      description: form.description.trim(),
      duration: form.duration.trim(),
      trainer: form.trainer.trim(),
      fee: Number(form.fee),
    };

    setSubmitting(true);
    try {
      if (isEditMode) {
        await updateCourse(id, payload, authHeader);
        navigate('/admin/dashboard', {
          replace: true,
          state: { message: `Course "${payload.title}" updated successfully.` },
        });
      } else {
        await createCourse(payload, authHeader);
        navigate('/admin/dashboard', {
          replace: true,
          state: { message: `Course "${payload.title}" added successfully.` },
        });
      }
    } catch (err) {
      setServerError(extractErrorMessage(err, 'Failed to save course.'));
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return <div className="card">Loading course form...</div>;
  }

  return (
    <div style={{ maxWidth: '680px', margin: '0 auto' }}>
      <div className="page-header">
        <div>
          <h1 className="page-title">{isEditMode ? 'Update Course' : 'Add New Course'}</h1>
          <p className="page-subtitle">
            {isEditMode
              ? 'Modify the course information and save changes.'
              : 'Enter details to publish a new training course.'}
          </p>
        </div>
        <Link to="/admin/dashboard" className="btn btn-outline">
          Back to Dashboard
        </Link>
      </div>

      <div className="card">
        <AlertBanner type="error" message={serverError} onClose={() => setServerError('')} />

        <form onSubmit={handleSubmit} noValidate>
          <div className="form-group">
            <label htmlFor="course-title">Course Title</label>
            <input
              id="course-title"
              name="title"
              type="text"
              className="form-control"
              value={form.title}
              onChange={handleChange}
              placeholder="e.g. Spring Boot Microservices"
            />
            {errors.title && <div className="form-error">{errors.title}</div>}
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label htmlFor="course-category">Category</label>
              <input
                id="course-category"
                name="category"
                type="text"
                className="form-control"
                value={form.category}
                onChange={handleChange}
                placeholder="e.g. Java & Spring Boot"
              />
              {errors.category && <div className="form-error">{errors.category}</div>}
            </div>

            <div className="form-group">
              <label htmlFor="course-duration">Duration</label>
              <input
                id="course-duration"
                name="duration"
                type="text"
                className="form-control"
                value={form.duration}
                onChange={handleChange}
                placeholder="e.g. 8 Weeks"
              />
              {errors.duration && <div className="form-error">{errors.duration}</div>}
            </div>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label htmlFor="course-trainer">Trainer</label>
              <input
                id="course-trainer"
                name="trainer"
                type="text"
                className="form-control"
                value={form.trainer}
                onChange={handleChange}
                placeholder="e.g. Ananya Sharma"
              />
              {errors.trainer && <div className="form-error">{errors.trainer}</div>}
            </div>

            <div className="form-group">
              <label htmlFor="course-fee">Fee (INR)</label>
              <input
                id="course-fee"
                name="fee"
                type="number"
                min="0"
                step="0.01"
                className="form-control"
                value={form.fee}
                onChange={handleChange}
                placeholder="e.g. 3999"
              />
              {errors.fee && <div className="form-error">{errors.fee}</div>}
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="course-description">Description</label>
            <textarea
              id="course-description"
              name="description"
              rows="4"
              className="form-control"
              value={form.description}
              onChange={handleChange}
              placeholder="Describe the syllabus, prerequisites, and learning outcomes..."
            />
            {errors.description && <div className="form-error">{errors.description}</div>}
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Saving...' : isEditMode ? 'Update Course' : 'Add Course'}
            </button>
            <Link to="/admin/dashboard" className="btn btn-outline">
              Cancel
            </Link>
          </div>
        </form>
      </div>
    </div>
  );
}
