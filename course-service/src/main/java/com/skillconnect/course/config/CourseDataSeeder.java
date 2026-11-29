package com.skillconnect.course.config;

import com.skillconnect.course.entity.Course;
import com.skillconnect.course.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class CourseDataSeeder {

    @Bean
    @ConditionalOnProperty(name = "skillconnect.seed.courses", havingValue = "true", matchIfMissing = true)
    CommandLineRunner seedCourses(CourseRepository courseRepository) {
        return args -> {
            if (courseRepository.count() == 0) {
                courseRepository.saveAll(List.of(
                        new Course(
                                "Java Full Stack Development",
                                "Java & Spring Boot",
                                "Master Core Java, Spring Boot REST APIs, Spring Data JPA, Hibernate, MySQL, and React JS integration.",
                                "12 Weeks",
                                "Ananya Sharma",
                                new BigDecimal("4999.00")
                        ),
                        new Course(
                                "React JS Frontend Mastery",
                                "Frontend Development",
                                "Build modern single-page applications using React hooks, React Router, form validation, and REST API integration.",
                                "8 Weeks",
                                "Rahul Verma",
                                new BigDecimal("3499.00")
                        ),
                        new Course(
                                "Microservices with Spring Boot",
                                "Cloud & Microservices",
                                "Design independent Spring Boot microservices, inter-service REST communication, exception handling, and database isolation.",
                                "6 Weeks",
                                "Priya Nair",
                                new BigDecimal("4499.00")
                        ),
                        new Course(
                                "MySQL 8 Database Engineering",
                                "Database",
                                "Learn relational modeling, indexing, joins, transactions, and JPA/Hibernate query optimization for production apps.",
                                "5 Weeks",
                                "Karthik Menon",
                                new BigDecimal("2499.00")
                        )
                ));
            }
        };
    }
}
