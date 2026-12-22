package dev.jobapp;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface JobStore extends JpaRepository<Job, Long> {
    List<Job> findByPostProfileContainingIgnoreCaseOrPostDescContainingIgnoreCaseOrderByPostIdDesc(
        String title, String description);
}
