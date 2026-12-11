-- statistic view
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
ORDER BY total_used DESC, total_likes DESC

-- find the most used tag (tag yang tidak digunakan tidak akan tampil), uncomment jika diperlukan ajah
-- SELECT 
-- 	id_tag, 
-- 	COUNT(id_img) AS "total_used"
-- FROM image_tag
-- GROUP BY id_tag
-- ORDER BY total_used DESC;

-- SELECT
-- 	t.id_tag,
-- 	t.name_tag,
-- 	total_used
-- FROM
-- 	tag AS t 
-- 	INNER JOIN
-- 	(SELECT 
-- 		id_tag, 
-- 		COUNT(id_img) AS "total_used"
-- 	FROM image_tag
-- 	GROUP BY id_tag) AS total_used_agg
-- 		ON t.id_tag = total_used_agg.id_tag
-- ORDER BY total_used DESC;