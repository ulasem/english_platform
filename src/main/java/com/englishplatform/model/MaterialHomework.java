package com.englishplatform.model;

public class MaterialHomework {
    private Long id;
    private Material material;
    private int orderNumber;
    private String title;
    private String tasksDescription;

    public MaterialHomework(Long id, Material material, int orderNumber, String title, String tasksDescription) {
        this.id = id;
        this.material = material;
        this.orderNumber = orderNumber;
        this.title = title;
        this.tasksDescription = tasksDescription;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(int orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTasksDescription() {
        return tasksDescription;
    }

    public void setTasksDescription(String tasksDescription) {
        this.tasksDescription = tasksDescription;
    }

    @Override
    public String toString() {
        return "MaterialHomework{id=" + id +
                ", material='" + (material == null ? null : material.getTitle()) + '\'' +
                ", orderNumber=" + orderNumber +
                ", title='" + title + '\'' +
                ", tasksDescription='" + tasksDescription + "'}";
    }
}