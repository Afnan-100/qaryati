INSERT INTO village (current_name_ar, current_name_en, governorate, status)
SELECT 'بتّير', 'Battir', 'Bethlehem', 'PUBLISHED'
WHERE NOT EXISTS (
    SELECT 1 FROM village
    WHERE lower(current_name_en) = 'battir' OR current_name_ar IN ('بتير', 'بتّير')
);

WITH references_to_add (title, url) AS (
    VALUES ('Battir World Heritage Nomination Dossier', 'https://whc.unesco.org/document/167419#page=95'),
           ('Battir cultural landscape and agricultural economy', 'https://whc.unesco.org/document/204945#page=46'),
           ('Palestinian Ministry of Education kindergarten directory', 'https://www.moe.edu.ps/kindergartens?page=14'),
           ('Palestinian Central Bureau of Statistics: Battir public facilities', 'https://www.pcbs.gov.ps/Downloads/book626.pdf#page=23')
)
INSERT INTO source (title, url)
SELECT r.title, r.url FROM references_to_add r
WHERE NOT EXISTS (SELECT 1 FROM source s WHERE s.url = r.url);

WITH battir AS (
    SELECT id FROM village
    WHERE lower(current_name_en) = 'battir' OR current_name_ar IN ('بتير', 'بتّير')
    ORDER BY id LIMIT 1
),
entries (category, name, description, url) AS (
    VALUES
    ('AGRICULTURE', 'الزيتون', 'تُزرع أشجار الزيتون على المصاطب البعلية في بتّير.', 'https://whc.unesco.org/document/167419#page=95'),
    ('AGRICULTURE', 'العنب', 'تضم المصاطب البعلية في بتّير كروم العنب.', 'https://whc.unesco.org/document/167419#page=95'),
    ('AGRICULTURE', 'الباذنجان البتيري', 'صنف محلي موثّق ضمن إنتاج الخضروات في بتّير.', 'https://whc.unesco.org/document/204945#page=46'),
    ('ECONOMY', 'إنتاج الخضروات', 'يوثّق المصدر أهمية الزراعة وإنتاج الخضروات تقليديًا في اقتصاد بتّير.', 'https://whc.unesco.org/document/204945#page=46'),
    ('FACILITY', 'روضة بتير', 'مدرجة في دليل رياض الأطفال التابع لوزارة التربية والتعليم تحت جمعية بتير الخيرية.', 'https://www.moe.edu.ps/kindergartens?page=14'),
    ('FACILITY', 'العيادة الطبية في بتّير', 'يذكر ملف التجمع الصادر عن الجهاز المركزي للإحصاء وجود عيادة. لا يحدد الاسم الرسمي أو حالة التشغيل الحالية.', 'https://www.pcbs.gov.ps/Downloads/book626.pdf#page=23')
)
INSERT INTO village_community_item (village_id, category, name, description, source_id)
SELECT b.id, e.category, e.name, e.description,
       (SELECT min(s.id) FROM source s WHERE s.url = e.url)
FROM battir b CROSS JOIN entries e
WHERE NOT EXISTS (
    SELECT 1 FROM village_community_item existing
    WHERE existing.village_id = b.id AND existing.category = e.category AND existing.name = e.name
);
