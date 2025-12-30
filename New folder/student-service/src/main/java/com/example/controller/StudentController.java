package com.example.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.entity.StudentEntity;
import com.example.requestBody.StudentRequest;
import com.example.service.StudentService;

@RestController
@RequestMapping(name = "student")
public class StudentController {

	@Autowired
	private StudentService service;

	@PostMapping("/students")
	public StudentEntity addStudent(@RequestBody StudentRequest request) {
		return service.addStudent(request);

	}

	@GetMapping("/students")
	public List<StudentEntity> getAllStudent() {
		return service.getAllStudents();

	}

	@GetMapping("/students/{id}")
	public StudentEntity getStudent(@PathVariable("id") int id) {
		return service.getStudent(id);

	}

	@PutMapping("/students/{id}")
	public StudentEntity updateStudent(@PathVariable("id") int id, @RequestBody StudentRequest request) {
		return service.updateStudent(id, request);

	}

	@DeleteMapping("/students/{id}")
	public void deleteStudent(@PathVariable("id") int id) {
		service.deletStudent(id);
	}
}
