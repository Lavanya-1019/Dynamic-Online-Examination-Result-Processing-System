package com.exam.onlineexam.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import com.exam.onlineexam.model.*;
import com.exam.onlineexam.service.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
public class MainController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private SubjectService subjectService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private ResultService resultService;

    // ==================== AUTHENTICATION PAGES ====================

    // Home page - redirects to login
    @GetMapping("/")
    public String home() {
        return "login";
    }

    // Show login page
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // Show register page
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // Register Student
    @PostMapping("/register")
    public String register(@RequestParam String username,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam String name,
                          Model model) {
        
        if (studentService.isUsernameExists(username)) {
            model.addAttribute("error", "Username already exists!");
            return "register";
        }
        
        if (studentService.isEmailExists(email)) {
            model.addAttribute("error", "Email already exists!");
            return "register";
        }

        Student student = new Student(username, email, password, name);
        studentService.register(student);
        model.addAttribute("success", "Registration successful! Please login.");
        return "login";
    }

    // Login Logic
    @PostMapping("/login")
    public String login(@RequestParam String username,
                       @RequestParam String password,
                       HttpSession session,
                       Model model) {

        // Check Admin first
        Admin admin = adminService.login(username, password);
        if (admin != null) {
            session.setAttribute("admin", admin);
            return "redirect:/admin-dashboard";
        }

        // Check Student
        Student student = studentService.login(username, password);
        if (student != null) {
            session.setAttribute("student", student);
            return "redirect:/student-dashboard";
        }

        model.addAttribute("error", "Invalid username or password!");
        return "login";
    }

    // ==================== STUDENT PAGES ====================

    // Student Dashboard - List all subjects
    @GetMapping("/student-dashboard")
    public String studentDashboard(HttpSession session, Model model) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return "redirect:/login";
        }
        
        List<Subject> subjects = subjectService.getAllSubjects();
        model.addAttribute("subjects", subjects);
        model.addAttribute("student", student);
        return "student_dashboard";
    }

    // Start Exam - Show first question
    @GetMapping("/exam/{subjectId}")
    public String startExam(@PathVariable Integer subjectId,
                           HttpSession session, Model model) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return "redirect:/login";
        }

        List<Question> questions = questionService.getQuestionsBySubjectId(subjectId);
        if (questions.isEmpty()) {
            model.addAttribute("error", "No questions available for this subject!");
            return "student_dashboard";
        }

        Subject subject = subjectService.getSubjectById(subjectId);
        session.setAttribute("currentSubject", subject);
        session.setAttribute("examQuestions", questions);
        session.setAttribute("currentQuestionIndex", 0);
        session.setAttribute("startTime", System.currentTimeMillis());

        model.addAttribute("question", questions.get(0));
        model.addAttribute("questionNumber", 1);
        model.addAttribute("totalQuestions", questions.size());
        model.addAttribute("subject", subject);
        return "exam";
    }

    // Next Question
    @PostMapping("/next-question")
    public String nextQuestion(@RequestParam(defaultValue = "A") String answer,
                              HttpSession session, Model model) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return "redirect:/login";
        }

        int currentIndex = (Integer) session.getAttribute("currentQuestionIndex");
        List<Question> questions = (List<Question>) session.getAttribute("examQuestions");

        // Store the answer
        if (!questions.get(currentIndex).getCorrectAnswer().isEmpty()) {
            session.setAttribute("answer_" + currentIndex, answer);
        }

        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            session.setAttribute("currentQuestionIndex", currentIndex);
            model.addAttribute("question", questions.get(currentIndex));
            model.addAttribute("questionNumber", currentIndex + 1);
            model.addAttribute("totalQuestions", questions.size());
            model.addAttribute("subject", session.getAttribute("currentSubject"));
            return "exam";
        }

        return "redirect:/submit-exam";
    }

    // Previous Question
    @PostMapping("/previous-question")
    public String previousQuestion(@RequestParam(defaultValue = "A") String answer,
                                  HttpSession session, Model model) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return "redirect:/login";
        }

        int currentIndex = (Integer) session.getAttribute("currentQuestionIndex");
        List<Question> questions = (List<Question>) session.getAttribute("examQuestions");

        // Store the answer
        session.setAttribute("answer_" + currentIndex, answer);

        if (currentIndex > 0) {
            currentIndex--;
            session.setAttribute("currentQuestionIndex", currentIndex);
            model.addAttribute("question", questions.get(currentIndex));
            model.addAttribute("questionNumber", currentIndex + 1);
            model.addAttribute("totalQuestions", questions.size());
            model.addAttribute("subject", session.getAttribute("currentSubject"));
            return "exam";
        }

        model.addAttribute("question", questions.get(currentIndex));
        model.addAttribute("questionNumber", currentIndex + 1);
        model.addAttribute("totalQuestions", questions.size());
        model.addAttribute("subject", session.getAttribute("currentSubject"));
        return "exam";
    }

    // Submit Exam - Calculate Result
    @PostMapping("/submit-exam")
    public String submitExam(@RequestParam(required = false, defaultValue = "A") String answer,
                            HttpSession session, Model model) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return "redirect:/login";
        }

        int currentIndex = (Integer) session.getAttribute("currentQuestionIndex");
        List<Question> questions = (List<Question>) session.getAttribute("examQuestions");
        Subject subject = (Subject) session.getAttribute("currentSubject");

        // Store the last answer
        session.setAttribute("answer_" + currentIndex, answer);

        // Calculate marks
        int marksObtained = 0;
        int totalMarks = questions.size();

        for (int i = 0; i < questions.size(); i++) {
            String studentAnswer = (String) session.getAttribute("answer_" + i);
            if (studentAnswer != null && studentAnswer.equals(questions.get(i).getCorrectAnswer())) {
                marksObtained++;
            }
        }

        double percentage = (marksObtained * 100.0) / totalMarks;

        // Save result
        Result result = new Result(student.getId(), subject.getId(), marksObtained, totalMarks, percentage);
        resultService.saveResult(result);

        // Store in session for result page
        session.setAttribute("resultMarks", marksObtained);
        session.setAttribute("totalMarks", totalMarks);
        session.setAttribute("resultPercentage", percentage);

        return "redirect:/result";
    }

    // Result Page
    @GetMapping("/result")
    public String result(HttpSession session, Model model) {
        Student student = (Student) session.getAttribute("student");
        if (student == null) {
            return "redirect:/login";
        }

        Integer marks = (Integer) session.getAttribute("resultMarks");
        Integer total = (Integer) session.getAttribute("totalMarks");
        Double percentage = (Double) session.getAttribute("resultPercentage");
        Subject subject = (Subject) session.getAttribute("currentSubject");

        model.addAttribute("student", student);
        model.addAttribute("marks", marks);
        model.addAttribute("total", total);
        model.addAttribute("percentage", percentage);
        model.addAttribute("subject", subject);

        // Clear exam session
        session.removeAttribute("examQuestions");
        session.removeAttribute("currentQuestionIndex");
        session.removeAttribute("currentSubject");

        return "result";
    }

    // ==================== ADMIN PAGES ====================

    // Admin Dashboard
    @GetMapping("/admin-dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return "redirect:/login";
        }

        List<Subject> subjects = subjectService.getAllSubjects();
        model.addAttribute("subjects", subjects);
        model.addAttribute("admin", admin);
        return "admin_dashboard";
    }

    // Add Question Page
    @GetMapping("/add-question")
    public String addQuestionPage(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return "redirect:/login";
        }

        List<Subject> subjects = subjectService.getAllSubjects();
        model.addAttribute("subjects", subjects);
        return "add_question";
    }

    // Save Question
    @PostMapping("/add-question")
    public String saveQuestion(@RequestParam Integer subjectId,
                              @RequestParam String questionText,
                              @RequestParam String optionA,
                              @RequestParam String optionB,
                              @RequestParam String optionC,
                              @RequestParam String optionD,
                              @RequestParam String correctAnswer,
                              HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return "redirect:/login";
        }

        Question question = new Question(subjectId, questionText, optionA, optionB, optionC, optionD, correctAnswer);
        questionService.addQuestion(question);

        // Update total questions in subject
        Subject subject = subjectService.getSubjectById(subjectId);
        subject.setTotalQuestions(questionService.getTotalQuestionsBySubject(subjectId));
        subjectService.addSubject(subject);

        model.addAttribute("success", "Question added successfully!");
        List<Subject> subjects = subjectService.getAllSubjects();
        model.addAttribute("subjects", subjects);
        return "add_question";
    }

    // View Results Page
    @GetMapping("/view-results")
    public String viewResults(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return "redirect:/login";
        }

        List<Subject> subjects = subjectService.getAllSubjects();
        List<Result> results = resultService.getAllResults();

        // Add student and subject names to model for display
        Map<Integer, String> studentNames = new HashMap<>();
        Map<Integer, String> subjectNames = new HashMap<>();
        
        for (Result result : results) {
            Student student = studentService.getStudentById(result.getStudentId());
            Subject subject = subjectService.getSubjectById(result.getSubjectId());
            if (student != null) {
                studentNames.put(result.getStudentId(), student.getName());
            }
            if (subject != null) {
                subjectNames.put(result.getSubjectId(), subject.getName());
            }
        }

        model.addAttribute("subjects", subjects);
        model.addAttribute("results", results);
        model.addAttribute("studentNames", studentNames);
        model.addAttribute("subjectNames", subjectNames);
        return "view_results";
    }

    // View Results by Subject
    @GetMapping("/view-results/{subjectId}")
    public String viewResultsBySubject(@PathVariable Integer subjectId,
                                      HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
            return "redirect:/login";
        }

        Subject subject = subjectService.getSubjectById(subjectId);
        List<Result> results = resultService.getResultsBySubjectId(subjectId);
        List<Subject> allSubjects = subjectService.getAllSubjects();

        // Add student and subject names to model
        Map<Integer, String> studentNames = new HashMap<>();
        Map<Integer, String> subjectNames = new HashMap<>();
        for (Result result : results) {
            Student student = studentService.getStudentById(result.getStudentId());
            Subject resSubject = subjectService.getSubjectById(result.getSubjectId());
            if (student != null) {
                studentNames.put(result.getStudentId(), student.getName());
            }
            if (resSubject != null) {
                subjectNames.put(result.getSubjectId(), resSubject.getName());
            }
        }

        model.addAttribute("subject", subject);
        model.addAttribute("subjects", allSubjects);
        model.addAttribute("results", results);
        model.addAttribute("studentNames", studentNames);
        model.addAttribute("subjectNames", subjectNames);
        return "view_results";
    }

    // ==================== LOGOUT ====================

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}