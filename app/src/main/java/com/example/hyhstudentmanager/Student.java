package com.example.hyhstudentmanager;

import java.io.Serializable;

// 学生实体类
public class Student implements Serializable {
    // 学号
    private final int id;
    // 姓名
    private final String name;
    // 学院
    private final String dept;
    // 年龄
    private final int age;
    // 电话
    private final String phone;

    // 构造方法
    public Student(int id, String name, String dept, int age, String phone) {
        this.id = id;
        this.name = name;
        this.dept = dept;
        this.age = age;
        this.phone = phone;
    }

    // 获取学号
    public int getId() {
        return id;
    }

    // 获取姓名
    public String getName() {
        return name;
    }

    // 获取学院
    public String getDept() {
        return dept;
    }

    // 获取年龄
    public int getAge() {
        return age;
    }

    // 获取电话
    public String getPhone() {
        return phone;
    }
}
