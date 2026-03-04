package com.example.spring_thymeleaf_lab.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.spring_thymeleaf_lab.models.Student;
import com.example.spring_thymeleaf_lab.services.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService service;

    private static final String[] MAJORS = {
            "Informatique",
            "Génie Civil",
            "Génie Mécanique",
            "Électrique",
            "Réseaux",
            "Data Science"
    };

    public StudentController(StudentService service) {
        this.service = service;
    }

    // LIST + SEARCH (name or major)
    @GetMapping({"/list", ""})
    public String listStudents(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("students", service.search(q));
        model.addAttribute("q", q == null ? "" : q);
        return "students/list";
    }

    // FORM
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("majors", MAJORS);
        return "students/register";
    }

    // SUBMIT
    @PostMapping("/register")
    public String registerStudent(@Valid @ModelAttribute("student") Student student,
                                  BindingResult result,
                                  Model model) {
        if (result.hasErrors()) {
            model.addAttribute("majors", MAJORS);
            return "students/register";
        }
        service.add(student);
        return "redirect:/students/list";
    }

    // DELETE
    @PostMapping("/delete/{id}")
    public String deleteStudent(@PathVariable("id") long id,
                                @RequestParam(name = "q", required = false) String q) {
        service.deleteById(id);

        if (q != null && !q.isBlank()) {
            return "redirect:/students/list?q=" + q;
        }
        return "redirect:/students/list";
    }

    // DASHBOARD STATS
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", service.statsByMajor());
        model.addAttribute("total", service.findAll().size());
        return "students/dashboard";
    }
}