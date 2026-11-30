package com.englishplatform.model;

public class StudentHomework {
    private Long id;
    private TeacherStudent teacherStudent;
    private MaterialHomework homeworkTemplate;
    private HomeworkStatus status;

    public StudentHomework(Long id, TeacherStudent teacherStudent, MaterialHomework homeworkTemplate) {
        this.id = id;
        this.teacherStudent = teacherStudent;
        this.homeworkTemplate = homeworkTemplate;
        this.status = HomeworkStatus.ASSIGNED;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TeacherStudent getTeacherStudent() {
        return teacherStudent;
    }

    public void setTeacherStudent(TeacherStudent teacherStudent) {
        this.teacherStudent = teacherStudent;
    }

    public MaterialHomework getHomeworkTemplate() {
        return homeworkTemplate;
    }

    public void setHomeworkTemplate(MaterialHomework homeworkTemplate) {
        this.homeworkTemplate = homeworkTemplate;
    }

    public HomeworkStatus getStatus() {
        return status;
    }

    public void setStatus(HomeworkStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "StudentHomework{id=" + id +
                ", student='" + teacherStudent.getStudent().getName() + '\'' +
                ", homework='" + homeworkTemplate.getTitle() + '\'' +
                ", status=" + status + '}';
    }
}