package jp.ecom_plat.saigaitask.entity.db;

import jakarta.persistence.*;

@Entity
@Table(name = "aipromptmng_info")
@lombok.Getter
@lombok.Setter
public class AipromptmngInfo {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(precision = 19, nullable = false, unique = true)
	public Long id;

	@Column(length = 255, nullable = true, unique = false)
	public Integer type;

	@Column(precision = 19, nullable = true, unique = false)
	public Long localgovinfoid;

	@Column(length = 255, nullable = true, unique = false)
	public String text;

	@Column(precision = 10, nullable = true, unique = false)
	public Integer disporder;

	@Column(length = 255, nullable = true, unique = false)
	public String note;

	@Column(length = 1, nullable = false, unique = false)
	public Boolean valid;
}
