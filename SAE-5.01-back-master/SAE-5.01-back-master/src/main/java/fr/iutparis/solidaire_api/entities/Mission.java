package fr.iutparis.solidaire_api.entities;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "missions")
public class Mission {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String title;
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private String location;
  private Integer maxVolunteers;

  private String status; // 'open', 'full', etc.

  @ManyToOne
  @JoinColumn(name = "association_id")
  @JsonIgnore 
  private Association association;

  @OneToMany(mappedBy = "mission")
  @JsonIgnore 
  private Set<MissionParticipation> participations;

  public Mission() {
  }

  public Mission(Long id, String title, LocalDateTime startTime, LocalDateTime endTime, String location, Integer maxVolunteers, String status, Association association, Set<MissionParticipation> participations) {
    this.id = id;
    this.title = title;
    this.startTime = startTime;
    this.endTime = endTime;
    this.location = location;
    this.maxVolunteers = maxVolunteers;
    this.status = status;
    this.association = association;
    this.participations = participations;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public LocalDateTime getStartTime() {
    return startTime;
  }

  public void setStartTime(LocalDateTime startTime) {
    this.startTime = startTime;
  }

  public LocalDateTime getEndTime() {
    return endTime;
  }

  public void setEndTime(LocalDateTime endTime) {
    this.endTime = endTime;
  }

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public Integer getMaxVolunteers() {
    return maxVolunteers;
  }

  public void setMaxVolunteers(Integer maxVolunteers) {
    this.maxVolunteers = maxVolunteers;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public Association getAssociation() {
    return association;
  }

  public void setAssociation(Association association) {
    this.association = association;
  }

  public Set<MissionParticipation> getParticipations() {
    return participations;
  }

  public void setParticipations(Set<MissionParticipation> participations) {
    this.participations = participations;
  }

  @Override
  public String toString() {
      return "Mission{id=" + id + ", title='" + title + "'}";
  }
}
