package com.acme.apimonetization.catalog;
import com.acme.apimonetization.auth.UserAccount;
import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity @Table(name="published_apis") @Getter @Setter @NoArgsConstructor
public class PublishedApi extends BaseEntity {
    @Column(nullable=false,unique=true,length=100) private String slug;
    @Column(nullable=false,length=150) private String name;
    @Column(nullable=false,length=2000) private String description;
    @Column(nullable=false,length=500) private String baseUrl;
    @Column(length=500) private String documentationUrl;
    @ElementCollection(fetch=FetchType.LAZY) @CollectionTable(name="api_tags",joinColumns=@JoinColumn(name="api_id")) @Column(name="tag",length=50)
    private Set<String> tags=new HashSet<>();
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private ApiStatus status=ApiStatus.DRAFT;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="owner_id",nullable=false) private UserAccount owner;
    @Column(length=500) private String reviewComment;
}
