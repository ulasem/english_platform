package com.englishplatform.model;

public class TeacherStudent {
    private Long id;
    private User teacher;
    private User student;
    private Material currentMaterial;

    public TeacherStudent(Long id, User teacher, User student, Material currentMaterial) {
        if (teacher.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException("teacher must have the role TEACHER");
        }
        if (student.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("student must have the role STUDENT");
        }
        this.id = id;
        this.teacher = teacher;
        this.student = student;
        this.currentMaterial = currentMaterial;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getTeacher() {
        return teacher;
    }

    public void setTeacher(User teacher) {
        this.teacher = teacher;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public Material getCurrentMaterial() {
        return currentMaterial;
    }

    public void setCurrentMaterial(Material currentMaterial) {
        this.currentMaterial = currentMaterial;
    }

    @Override
    public String toString() {
        return "TeacherStudent{id=" + id +
                ", teacher='" + teacher.getName() + '\'' +
                ", student='" + student.getName() + '\'' +
                ", currentMaterial=" + (currentMaterial == null ? null : "'" + currentMaterial.getTitle() + "'") +
                '}';
    }
}