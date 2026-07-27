package com.acme.apimonetization.catalog;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import java.util.*;
public interface PublishedApiRepository extends JpaRepository<PublishedApi,UUID> {
 boolean existsBySlugIgnoreCase(String slug);
 @Query("select distinct a from PublishedApi a left join a.tags t where a.status = :status and (:q is null or lower(a.name) like lower(concat('%',:q,'%')) or lower(a.description) like lower(concat('%',:q,'%'))) and (:tag is null or lower(t)=lower(:tag))")
 Page<PublishedApi> search(@Param("status") ApiStatus status,@Param("q") String query,@Param("tag") String tag,Pageable pageable);
}
