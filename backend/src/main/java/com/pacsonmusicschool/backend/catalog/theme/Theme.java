package com.pacsonmusicschool.backend.catalog.theme;

import com.pacsonmusicschool.backend.catalog.subject.Subject;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "theme",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_theme_subject_position",
                columnNames = {"subject_id", "position"}
        ))
@Getter
@Setter
@NoArgsConstructor
public class Theme {
    // PRIMARY KEY
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // FOREIGN KEY SUBJECT_ID
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    // POSITION
    @Column(name = "position", nullable = false)
    @Min(1)
    @Max(4)
    private Integer position;

    // NAME (varchar(100), NOT NULL)
    @NotBlank(message = "Name is required")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    // DESCRIPTION
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // ACTIVE
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    public Theme(String name, Subject subject) {
        this.name = name;
        this.subject = subject;
    }
}
 /*
        PK id (long, NOT NULL)
        FK subject_id (long, NOT NULL)
        position (int, NOT NULL, 1-4)
        name (varchar(100), NOT NULL)
        description (text, nullable)
        active (boolean, NOT NULL, default true)
        RELATION

        subject 1 ---- 4 theme. Every theme belongs to one subject.
        theme 1 ---- 0..N theme_run. A theme has many editions over time.
        RULES

        Unique (subject_id, position). CHECK position between 1 and 4. The unique also serves as the index on subject_id.
        "Exactly four themes per subject" is checked in the service.
        A theme belongs to the subject, not to a teacher. A new primary teacher teaches the existing themes.
        Admin edits write audit_log (THEME_UPDATE).
        Example: Piano (subject 1) has themes 1 to 4. Theme 2 has a run in January (run 14) and again in May (run 22).
    */
