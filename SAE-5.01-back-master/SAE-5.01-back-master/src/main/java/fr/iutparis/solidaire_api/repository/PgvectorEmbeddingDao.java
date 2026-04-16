package fr.iutparis.solidaire_api.repository;

import java.util.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnBean(name = "pgJdbcTemplate")
public class PgvectorEmbeddingDao {

  private final JdbcTemplate jdbc;

  public PgvectorEmbeddingDao(@Qualifier("pgJdbcTemplate") JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public boolean isEnabled() {
    return jdbc != null;
  }

  public void init() {
    if (!isEnabled()) return;
    try {
      jdbc.execute("CREATE EXTENSION IF NOT EXISTS vector");
      jdbc.execute(
          "CREATE TABLE IF NOT EXISTS service_embeddings (service_id bigint primary key, embedding vector(384))");
    } catch (Exception ignored) {}
  }

  public void saveEmbedding(long serviceId, float[] vec) {
    if (!isEnabled()) return;
    String literal = toVectorLiteral(vec);
    jdbc.update(
        "INSERT INTO service_embeddings(service_id, embedding) VALUES (?, CAST(? AS vector)) "
            + "ON CONFLICT (service_id) DO UPDATE SET embedding = CAST(EXCLUDED.embedding AS vector)",
        serviceId,
        literal);
  }

  public Map<Long, float[]> loadAll() {
    Map<Long, float[]> out = new HashMap<>();
    if (!isEnabled()) return out;
    jdbc.query(
        "SELECT service_id, embedding::text AS emb FROM service_embeddings",
        rs -> {
          long id = rs.getLong("service_id");
          String s = rs.getString("emb");
          float[] v = parseVectorLiteral(s);
          if (v != null) out.put(id, v);
        });
    return out;
  }

  public List<Long> searchByEmbedding(float[] queryVec, int limit) {
    List<Long> ids = new ArrayList<>();
    if (!isEnabled()) return ids;
    String literal = toVectorLiteral(queryVec);
    List<Long> rows =
        jdbc.query(
            "SELECT service_id FROM service_embeddings ORDER BY embedding <-> CAST(? AS vector) LIMIT ?",
            new Object[] {literal, limit},
            (rs, rowNum) -> rs.getLong("service_id"));
    ids.addAll(rows);
    return ids;
  }

  private String toVectorLiteral(float[] v) {
    StringBuilder sb = new StringBuilder();
    sb.append('[');
    for (int i = 0; i < v.length; i++) {
      if (i > 0) sb.append(',');
      sb.append(Float.toString(v[i]));
    }
    sb.append(']');
    return sb.toString();
  }

  private float[] parseVectorLiteral(String s) {
    if (s == null || s.isBlank()) return null;
    String t = s.trim();
    if (t.startsWith("[")) t = t.substring(1);
    if (t.endsWith("]")) t = t.substring(0, t.length() - 1);
    String[] parts = t.split(",");
    float[] v = new float[parts.length];
    try {
      for (int i = 0; i < parts.length; i++) {
        v[i] = Float.parseFloat(parts[i].trim());
      }
      return v;
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
