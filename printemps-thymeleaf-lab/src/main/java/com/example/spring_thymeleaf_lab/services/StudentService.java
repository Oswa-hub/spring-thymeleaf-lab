package com.example.spring_thymeleaf_lab.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.spring_thymeleaf_lab.models.Student;

@Service
public class StudentService {

    private final List<Student> students = new ArrayList<>();
    private final AtomicLong idGen = new AtomicLong(1);

    public List<Student> findAll() {
        return new ArrayList<>(students);
    }

    public void add(Student student) {
        student.setId(idGen.getAndIncrement());
        students.add(student);
    }

    public boolean deleteById(long id) {
        return students.removeIf(s -> s.getId() == id);
    }

    public List<Student> search(String q) {
        if (q == null || q.trim().isEmpty()) {
            return findAll();
        }

        String query = q.trim().toLowerCase();

        return students.stream()
                .filter(s ->
                        (s.getName() != null && s.getName().toLowerCase().contains(query)) ||
                        (s.getMajor() != null && s.getMajor().toLowerCase().contains(query))
                )
                .collect(Collectors.toList());
    }

    public Map<String, Long> statsByMajor() {
        return students.stream()
                .collect(Collectors.groupingBy(
                        s -> (s.getMajor() == null || s.getMajor().isBlank()) ? "Non spécifiée" : s.getMajor(),
                        Collectors.counting()
                ));
    }
}