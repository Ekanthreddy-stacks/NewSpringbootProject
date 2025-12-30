package com.example.service;

import java.util.List;

import com.example.entity.StudentEntity;
import com.example.requestBody.StudentRequest;

public interface StudentService {

	StudentEntity addStudent(StudentRequest request);

	List<StudentEntity> getAllStudents();

	StudentEntity getStudent(int id);

	StudentEntity updateStudent(int id, StudentRequest request);

	void deletStudent(int id);

}
