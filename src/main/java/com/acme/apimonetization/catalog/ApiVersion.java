package com.acme.apimonetization.catalog;
import com.acme.apimonetization.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
@Entity @Table(name="api_versions",uniqueConstraints=@UniqueConstraint(columnNames={"api_id","version_name"})) @Getter @Setter @NoArgsConstructor
public class ApiVersion extends BaseEntity {
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="api_id",nullable=false) private PublishedApi api;
    @Column(name="version_name",nullable=false,length=40) private String versionName;
    @Column(nullable=false,length=500) private String endpointUrl;
    @Column(columnDefinition="text") private String changelog;
    private Instant deprecatedAt; private Instant retiredAt;
}
