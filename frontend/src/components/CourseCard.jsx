import React from 'react';
import { Link } from 'react-router-dom';

export default function CourseCard({ course, isEnrolled = false }) {
  return (
    <article className="card course-card">
      <div className="course-card-top">
        <span className="badge">{course.category}</span>
        {isEnrolled && <span className="badge badge-success">Enrolled</span>}
      </div>

      <h3 className="course-title">{course.title}</h3>
      <p className="course-desc">
        {course.description.length > 120
          ? `${course.description.slice(0, 117)}...`
          : course.description}
      </p>

      <div className="course-meta">
        <span>Trainer: {course.trainer}</span>
        <span>Duration: {course.duration}</span>
      </div>

      <div className="course-card-footer">
        <strong className="course-fee">Rs. {Number(course.fee).toLocaleString('en-IN')}</strong>
        <Link to={`/courses/${course.id}`} className="btn btn-primary btn-sm">
          View Details
        </Link>
      </div>
    </article>
  );
}
