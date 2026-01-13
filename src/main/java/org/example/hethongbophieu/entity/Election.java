package org.example.hethongbophieu.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(name = "elections")
public class Election {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long electionId;

    @Column(nullable = false, length = 200)
    private String electionName;

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    // thay vì enum ElectionStatus: lưu "UPCOMING", "ACTIVE", "ENDED"
    @Column(length = 20)
    private String status;  // mặc định sẽ set trong @PrePersist

    private String contractAddress;
    private Integer chainId = 11155111;
    private String networkName = "Sepolia";

    private Integer totalEligibleVoters = 0;
    private Integer totalVotesCast = 0;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (status == null) status = "UPCOMING";
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
