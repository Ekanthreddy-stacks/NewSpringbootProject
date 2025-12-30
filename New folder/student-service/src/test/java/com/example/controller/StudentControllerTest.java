
package com.example.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Date;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;    // <-- correct import
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.entity.StudentEntity;
import com.example.requestBody.StudentRequest;
import com.example.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
/**
 * Simple web layer tests for StudentController using MockMvc.
 */
@WebMvcTest(controllers = StudentController.class)
class StudentControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private StudentService studentService;

  private StudentEntity sampleEntity(int id, String username) {
    StudentEntity e = new StudentEntity();
    e.setId(id);
    e.setUsername(username);
    e.setEmail(username + "@example.com");
    e.setMarks(85); // use double consistently
    e.setDob(Date.valueOf("2000-01-01"));
    return e;
  }

  private StudentRequest sampleRequest(String username) {
    StudentRequest req = new StudentRequest();
    req.setUsername(username);
    req.setEmail(username + "@example.com");
    req.setMarks(92); // use double consistently
    req.setDob(Date.valueOf("1998-08-15"));
    return req;
  }

  @Test
  @DisplayName("POST /students -> create StudentEntity")
  void addStudent_shouldCreate() throws Exception {
    StudentRequest req = sampleRequest("alice");
    StudentEntity saved = sampleEntity(1, "alice");
    when(studentService.addStudent(any(StudentRequest.class))).thenReturn(saved);

    mockMvc.perform(post("/students")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.username", is("alice")))
        .andExpect(jsonPath("$.email", is("alice@example.com")))
        .andExpect(jsonPath("$.marks", is(85.5)));

    verify(studentService, times(1)).addStudent(any(StudentRequest.class));
  }

  @Test
  @DisplayName("GET /students -> list students")
  void getAllStudents_shouldReturnList() throws Exception {
    List<StudentEntity> list = List.of(
        sampleEntity(1, "alice"),
        sampleEntity(2, "bob")
    );
    when(studentService.getAllStudents()).thenReturn(list);

    mockMvc.perform(get("/students"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[0].id", is(1)))
        .andExpect(jsonPath("$[0].username", is("alice")))
        .andExpect(jsonPath("$[1].id", is(2)))
        .andExpect(jsonPath("$[1].username", is("bob")));

    verify(studentService, times(1)).getAllStudents();
  }

  @Test
  @DisplayName("GET /students/{id} -> get student")
  void getStudent_shouldReturnById() throws Exception {
    StudentEntity s = sampleEntity(42, "charlie");
    when(studentService.getStudent(42)).thenReturn(s);

    mockMvc.perform(get("/students/{id}", 42))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(42)))
        .andExpect(jsonPath("$.username", is("charlie")));

    verify(studentService, times(1)).getStudent(42);
  }

  @Test
  @DisplayName("POST /students/{id} -> update student")
  void updateStudent_shouldUpdate() throws Exception {
    int id = 5;
    StudentRequest req = sampleRequest("delta");
    StudentEntity updated = sampleEntity(id, "delta");
    updated.setMarks(92);
    when(studentService.updateStudent(eq(id), any(StudentRequest.class))).thenReturn(updated);

    mockMvc.perform(post("/students/{id}", id)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(req)))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(id)))
        .andExpect(jsonPath("$.username", is("delta")))
        .andExpect(jsonPath("$.marks", is(92)));

    verify(studentService, times(1)).updateStudent(eq(id), any(StudentRequest.class));
  }

  @Test
  @DisplayName("DELETE /students/{id} -> delete student")
  void deleteStudent_shouldDelete() throws Exception {
    doNothing().when(studentService).deletStudent(9);

    mockMvc.perform(delete("/students/{id}", 9))
        .andExpect(status().isOk());

    verify(studentService, times(1)).deletStudent(9);
  }
}
