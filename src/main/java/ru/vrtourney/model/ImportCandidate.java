package ru.vrtourney.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="import_candidates")
public class ImportCandidate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=240) private String title;
 @Column(nullable=false,unique=true,length=600) private String url;
 @Column(name="received_at",nullable=false) private Instant receivedAt;
 @Column(nullable=false,length=16) private String status;
 protected ImportCandidate(){}
 public ImportCandidate(String title,String url){this.title=title;this.url=url;receivedAt=Instant.now();status="PENDING";}
 public Long getId(){return id;} public String getTitle(){return title;} public String getUrl(){return url;} public String getStatus(){return status;}
 public void setStatus(String status){this.status=status;}
}
