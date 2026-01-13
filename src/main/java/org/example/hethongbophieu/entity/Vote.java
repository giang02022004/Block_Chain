package org.example.hethongbophieu.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(
        name = "votes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"voter_id", "election_id"})
)
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long voteId;

    @ManyToOne
    @JoinColumn(name = "election_id", nullable = false)
    private Election election;

    @ManyToOne
    @JoinColumn(name = "voter_id", nullable = false)
    private User voter;

    @ManyToOne
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @Column(unique = true, nullable = false, length = 66)
    private String transactionHash;   // hash TX trên blockchain

    private Long blockNumber;

    @Column(length = 42, nullable = false)
    private String fromAddress;       // ví người bỏ phiếu

    @Column(length = 42, nullable = false)
    private String toAddress;         // địa chỉ contract

    private Boolean isVerified = false;

    @Column(length = 20)
    private String confirmationStatus; // "PENDING", "CONFIRMED", ...

    private Integer confirmations = 0;

    private String ipAddress;
    private String userAgent;
    private String deviceType;
    private String location;

    private LocalDateTime votedAt;
    private LocalDateTime confirmedAt;

    @PrePersist
    void onCreate() {
        votedAt = LocalDateTime.now();
        if (confirmationStatus == null) confirmationStatus = "PENDING";
    }
}
