package com.sofer.springcloud.msvc.cursos.repositories;

import com.sofer.springcloud.msvc.cursos.model.entities.Course;
import org.springframework.data.repository.CrudRepository;

public interface CourseRepository extends CrudRepository<Course,Long> {
}
