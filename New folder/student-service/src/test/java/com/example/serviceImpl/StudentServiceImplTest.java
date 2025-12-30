package com.example.serviceImpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.entity.StudentEntity;
import com.example.repository.StudenRepository;
import com.example.requestBody.StudentRequest;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

	@Mock
	private StudenRepository repo;

	@InjectMocks
	private StudentServiceImpl service; // concrete class under test

	@Test
	void addStudent() {
		// Arrange
		StudentRequest req = new StudentRequest();
		req.setUsername("manvith");
		req.setEmail("manvith@gamil.com");
		req.setMarks(88);

		Calendar cal = Calendar.getInstance();
		cal.set(1998, Calendar.JANUARY, 15);

		req.setDob(cal.getTime());

		// The entity that repo.save returns
		StudentEntity saved = new StudentEntity();
		saved.setId(1);
		saved.setUsername(req.getUsername());
		saved.setEmail(req.getEmail());
		saved.setMarks(req.getMarks());
		saved.setDob(req.getDob());

		when(repo.save(any(StudentEntity.class))).thenReturn(saved);

		// Act
		StudentEntity result = service.addStudent(req);

		// Assert
		assertThat(result.getId()).isEqualTo(1);
		assertThat(result.getUsername()).isEqualTo("manvith");
		verify(repo, times(1)).save(any(StudentEntity.class));
	}

	@Test
	void getAllStudents() {
		StudentEntity s1 = new StudentEntity();
		s1.setId(1);
		StudentEntity s2 = new StudentEntity();
		s2.setId(2);
		when(repo.findAll()).thenReturn(Arrays.asList(s1, s2));

		List<StudentEntity> list = service.getAllStudents();

		assertThat(list).hasSize(2);
		verify(repo).findAll();
	}

	@Test
	void getStudent() {
		StudentEntity s1 = new StudentEntity();
		s1.setId(42);
		when(repo.findById(42)).thenReturn(Optional.of(s1));

		StudentEntity result = service.getStudent(42);

		assertThat(result.getId()).isEqualTo(42);
		verify(repo).findById(42);
	}

	@Test
	void updateStudent() {
		StudentEntity existing = new StudentEntity();
		existing.setId(6);
		existing.setUsername("pandu");
		existing.setEmail("pandu@gmail.com");
		existing.setMarks(67);

		when(repo.findById(5)).thenReturn(Optional.of(existing));
		when(repo.save(any(StudentEntity.class))).thenAnswer(inv -> inv.getArgument(0));

		StudentRequest req = new StudentRequest();
		req.setUsername("new");
		req.setEmail("new@example.com");
		req.setMarks(95);

		Calendar cal = Calendar.getInstance();
		cal.set(1998, Calendar.AUGUST, 15);

		req.setDob(cal.getTime());
		Date expected = cal.getTime();
		StudentEntity updated = service.updateStudent(5, req);

		assertThat(updated.getUsername()).isEqualTo("new");
		assertThat(updated.getEmail()).isEqualTo("new@example.com");
		assertThat(updated.getMarks()).isEqualTo(95);
		assertThat(updated.getDob()).isEqualTo(expected);

		verify(repo).findById(5);
		verify(repo).save(any(StudentEntity.class));
	}

	@Test
	void deletStudent_shouldInvokeRepositoryDelete() {
		service.deletStudent(9);
		verify(repo).deleteById(9);
	}
}
