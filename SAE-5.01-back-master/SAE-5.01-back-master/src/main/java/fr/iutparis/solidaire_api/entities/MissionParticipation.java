package fr.iutparis.solidaire_api.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "mission_participations")
public class MissionParticipation {

  @EmbeddedId private MissionParticipationId id;

  @ManyToOne
  @MapsId("userId")
  private User user;

  @ManyToOne
  @MapsId("missionId")
  private Mission mission;

  private String status; // 'registered', 'present', 'absent'

  public MissionParticipation() {
  }

  public MissionParticipation(MissionParticipationId id, User user, Mission mission, String status) {
    this.id = id;
    this.user = user;
    this.mission = mission;
    this.status = status;
  }

  public MissionParticipationId getId() {
    return id;
  }

  public void setId(MissionParticipationId id) {
    this.id = id;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public Mission getMission() {
    return mission;
  }

  public void setMission(Mission mission) {
    this.mission = mission;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  // Clé composite statique
  @Embeddable
  public static class MissionParticipationId implements Serializable {
    private UUID userId;
    private Long missionId;

    public MissionParticipationId() {
    }

    public MissionParticipationId(UUID userId, Long missionId) {
      this.userId = userId;
      this.missionId = missionId;
    }

    public UUID getUserId() {
      return userId;
    }

    public void setUserId(UUID userId) {
      this.userId = userId;
    }

    public Long getMissionId() {
      return missionId;
    }

    public void setMissionId(Long missionId) {
      this.missionId = missionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MissionParticipationId that = (MissionParticipationId) o;
        return java.util.Objects.equals(userId, that.userId) &&
               java.util.Objects.equals(missionId, that.missionId);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(userId, missionId);
    }
  }
}
