package jp.ecom_plat.saigaitask.entity.db;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

@Entity
@Table(name = "aimapquestion_data")
@lombok.Getter
@lombok.Setter
public class AimapquestionData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(precision = 19, nullable = false, unique = true)
    public Long id;

    @Column(precision = 19, nullable = true, unique = false)
    public Long localgovinfoid;

    @Column(precision = 19, nullable = true, unique = false)
    public Long trackdataid;

    @Column(length = 255, nullable = true, unique = false)
    public String questiontext;

    @Column(precision = 10, nullable = true, unique = false)
    public Timestamp questiontime;

    @Column(length = 255, nullable = false, unique = false)
    public String status;

    @Column(precision = 5, scale = 2, nullable = true, unique = false)
    public double progress;
}
