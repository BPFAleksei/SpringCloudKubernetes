package com.sofer.springcloud.msvc.cursos.repositories;

import com.sofer.springcloud.msvc.cursos.model.entities.Course;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface CourseRepository extends CrudRepository<Course,Long> {
    @Transactional
    @Modifying
    @Query("delete from CourseUser cu where cu.id = :id")
    void deleteCourseUserById(@Param("id") Long id);
}
