package com.sofer.springcloud.msvc.cursos.model.entities;

import jakarta.persistence.*;

@Entity
@Table(name="cursos_usuario")
public class CourseUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long userId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CourseUser that = (CourseUser) o;

        // Si ambos tienen ID no nulos, comparar por ID
        if (id != null && that.id != null) {
            return id.equals(that.id);
        }

        // Si no hay ID (entidades transient), comparar por userId si está disponible
        if (userId != null && that.userId != null) {
            return userId.equals(that.userId);
        }

        return false;
    }

    @Override
    public int hashCode() {
        if (id != null) return id.hashCode();
        if (userId != null) return userId.hashCode();
        return System.identityHashCode(this);
    }
}
