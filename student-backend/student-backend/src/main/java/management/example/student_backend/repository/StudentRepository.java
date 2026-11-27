package management.example.student_backend.repository;

import management.example.student_backend.model.Student;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface StudentRepository
        extends MongoRepository<Student, String> {

}