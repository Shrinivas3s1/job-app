package dev.jobapp;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long postId;

    @NotBlank @Size(max = 90)
    public String postProfile;

    @NotBlank @Size(max = 2000)
    @Column(length = 2000)
    public String postDesc;

    @NotNull @Min(0) @Max(60)
    public Integer reqExperience;

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    @NotEmpty @Size(max = 12)
    public List<@NotBlank @Size(max = 40) String> postTechStack = new ArrayList<>();

    void apply(Job input) {
        postProfile = input.postProfile.strip();
        postDesc = input.postDesc.strip();
        reqExperience = input.reqExperience;
        postTechStack.clear();
        input.postTechStack.stream().map(String::strip).distinct().forEach(postTechStack::add);
    }
}
