package com.emailautomation.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "recipient_groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipientGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String groupName;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User ownerUser;
}
