package com.englishplatform.model;

public class Material {
    private Long id;
    private User teacher;
    private String title;
    private String level;
    private String fileUrl;
    private String imageUrl;

    public Material(Long id, User teacher, String title, String level, String fileUrl, String imageUrl) {
        this(id, teacher, title, level, fileUrl);
        this.imageUrl = imageUrl;
    }

    public Material(Long id, User teacher, String title, String level, String fileUrl) {
        this.id = id;
        this.teacher = teacher;
        this.title = title;
        this.level = level;
        this.fileUrl = fileUrl;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Override
    public String toString() {
        return "Material{id=" + id +
                ", teacher='" + (teacher == null ? null : teacher.getName()) + '\'' +
                ", title='" + title + '\'' +
                ", level='" + level + '\'' +
                ", fileUrl='" + fileUrl + "'}";
    }
}