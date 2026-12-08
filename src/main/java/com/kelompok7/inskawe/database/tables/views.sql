-- Statistic view untuk Tag Management
-- tag yang tidak digunakan masih akan tampil dengan value 0
CREATE VIEW tag_statistic_view AS
SELECT 
	t.id_tag,
	t.name_tag,
	COUNT(it.id_img) AS total_used,
	COALESCE(SUM(i.likes), 0) AS total_likes
FROM 
	tag AS t
	LEFT JOIN 
	image_tag AS it
		ON t.id_tag = it.id_tag
	LEFT JOIN 
	image AS i
		ON it.id_img = i.id_img
GROUP BY t.id_tag, t.name_tag
