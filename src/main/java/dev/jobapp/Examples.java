package dev.jobapp;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class Examples {
    private final JobStore store;

    Examples(JobStore store) {
        this.store = store;
    }

    @PostMapping({"/api/examples", "/load"})
    @Transactional
    void load() {
        if (store.count() != 0) throw new ResponseStatusException(HttpStatus.CONFLICT);
        add("Cloud Engineer", "Maintain deployment pipelines and improve observability for our platform.", 4, "AWS", "Docker", "Terraform");
        add("Data Analyst", "Explore customer trends and design dashboards for the operations team.", 1, "SQL", "Python", "Tableau");
        add("Product Designer", "Turn customer interviews into prototypes and accessible product experiences.", 3, "Figma", "Research");
        add("Frontend Engineer", "Build accessible interfaces and reusable components for our design system.", 2, "React", "TypeScript", "CSS");
        add("Java Developer", "Design reliable APIs and improve transaction processing for our payments team.", 3, "Java", "Spring Boot", "PostgreSQL");
    }

    private void add(String title, String summary, int years, String... skills) {
        Job job = new Job();
        job.postProfile = title;
        job.postDesc = summary;
        job.reqExperience = years;
        job.postTechStack.addAll(List.of(skills));
        store.save(job);
    }
}
