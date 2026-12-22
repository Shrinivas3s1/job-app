package dev.jobapp;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Transactional
class JobBoard {
    private final JobStore store;

    JobBoard(JobStore store) {
        this.store = store;
    }

    @GetMapping({"/api/jobs", "/jobPosts"})
    List<Job> list(@RequestParam(defaultValue = "") String q) {
        return q.isBlank() ? store.findAll(Sort.by("postId").descending()) : search(q.strip());
    }

    @GetMapping("/jobPosts/keyword/{keyword}")
    List<Job> search(@PathVariable String keyword) {
        return store.findByPostProfileContainingIgnoreCaseOrPostDescContainingIgnoreCaseOrderByPostIdDesc(
            keyword, keyword);
    }

    @GetMapping({"/api/jobs/{id}", "/jobPost/{id}"})
    Job read(@PathVariable long id) {
        return store.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping({"/api/jobs", "/jobPost"})
    @ResponseStatus(HttpStatus.CREATED)
    Job create(@Valid @RequestBody Job input) {
        Job job = new Job();
        job.apply(input);
        return store.save(job);
    }

    @PutMapping("/api/jobs/{id}")
    Job update(@PathVariable long id, @Valid @RequestBody Job input) {
        Job job = read(id);
        job.apply(input);
        return job;
    }

    @PutMapping("/jobPost")
    Job replace(@Valid @RequestBody Job input) {
        if (input.postId == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return update(input.postId, input);
    }

    @DeleteMapping({"/api/jobs/{id}", "/jobPost/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable long id) {
        store.delete(read(id));
    }
}
