import React, { useEffect, useMemo, useState } from 'react';
import AlertBanner from '../components/AlertBanner';
import CourseCard from '../components/CourseCard';
import { extractErrorMessage, fetchCourses, fetchStudentEnrollments } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function CourseListPage() {
  const { user, authHeader } = useAuth();

  const [allCourses, setAllCourses] = useState([]);
  const [courses, setCourses] = useState([]);
  const [enrolledIds, setEnrolledIds] = useState(new Set());
  const [keyword, setKeyword] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const loadInitialData = async () => {
    setLoading(true);
    setError('');
    try {
      const coursesData = await fetchCourses();
      setAllCourses(coursesData);
      setCourses(coursesData);

      if (user?.role === 'STUDENT') {
        const enrollments = await fetchStudentEnrollments(user.id, authHeader);
        setEnrolledIds(new Set(enrollments.map((item) => item.courseId)));
      }
    } catch (err) {
      setError(extractErrorMessage(err, 'Unable to load courses.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadInitialData();
  }, [user?.id]);

  const categories = useMemo(() => {
    return Array.from(new Set(allCourses.map((c) => c.category))).sort();
  }, [allCourses]);

  const handleSearch = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const filtered = await fetchCourses(keyword, selectedCategory);
      setCourses(filtered);
    } catch (err) {
      setError(extractErrorMessage(err, 'Failed to search courses.'));
    } finally {
      setLoading(false);
    }
  };

  const handleReset = async () => {
    setKeyword('');
    setSelectedCategory('');
    setLoading(true);
    setError('');
    try {
      const data = await fetchCourses();
      setCourses(data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Unable to reload courses.'));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Training Courses</h1>
          <p className="page-subtitle">Browse all available courses or search by course name or category.</p>
        </div>
      </div>

      <AlertBanner type="error" message={error} onClose={() => setError('')} />

      <form className="card filter-bar" onSubmit={handleSearch}>
        <input
          type="text"
          className="form-control"
          placeholder="Search by course title or category..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
        <select
          className="form-control"
          value={selectedCategory}
          onChange={(e) => setSelectedCategory(e.target.value)}
        >
          <option value="">All Categories</option>
          {categories.map((cat) => (
            <option key={cat} value={cat}>
              {cat}
            </option>
          ))}
        </select>
        <button type="submit" className="btn btn-primary">
          Search
        </button>
        <button type="button" className="btn btn-outline" onClick={handleReset}>
          Reset
        </button>
      </form>

      {loading ? (
        <div className="card">Loading courses...</div>
      ) : courses.length === 0 ? (
        <div className="card empty-state">
          <p>No courses matched your search criteria.</p>
          <button type="button" className="btn btn-outline btn-sm" onClick={handleReset}>
            Show All Courses
          </button>
        </div>
      ) : (
        <div className="grid-3">
          {courses.map((course) => (
            <CourseCard
              key={course.id}
              course={course}
              isEnrolled={enrolledIds.has(course.id)}
            />
          ))}
        </div>
      )}
    </div>
  );
}
