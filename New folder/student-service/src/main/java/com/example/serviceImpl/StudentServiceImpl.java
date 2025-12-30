package com.example.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.example.entity.StudentEntity;
import com.example.repository.StudenRepository;
import com.example.requestBody.StudentRequest;
import com.example.service.StudentService;

@Service
@CacheConfig(cacheNames = "students")
public class StudentServiceImpl implements StudentService {

	@Autowired
	private StudenRepository repo;

	@Override
	@CachePut(key = "#result.id", unless = "#result == null")
	public StudentEntity addStudent(StudentRequest request) {
		StudentEntity entity = new StudentEntity();
		entity.setUsername(request.getUsername());
		entity.setEmail(request.getEmail());
		entity.setMarks(request.getMarks());
		entity.setDob(request.getDob());
		StudentEntity save = repo.save(entity);
		return save;
	}

	@Override
	public List<StudentEntity> getAllStudents() {
		return repo.findAll();
	}

	@Override
	@Cacheable(key = "#id", unless = "#result == null")
	public StudentEntity getStudent(int id) {
		return repo.findById(id).get();
	}

	@Override
	@CachePut(key = "#id", unless = "#result == null")
	public StudentEntity updateStudent(int id, StudentRequest request) {
		StudentEntity entity = repo.findById(id).get();
		if (entity != null) {
			entity.setUsername(request.getUsername());
			entity.setEmail(request.getEmail());
			entity.setMarks(request.getMarks());
			entity.setDob(request.getDob());
			entity = repo.save(entity);
		}
		return entity;
	}

	@Override
	@CacheEvict(key = "#id")
	public void deletStudent(int id) {
		repo.deleteById(id);
	}

}
