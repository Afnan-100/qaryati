WITH data (title, url) AS (
    VALUES
    ('The Historic City of Nablus and its Environs', 'https://whc.unesco.org/en/tentativelists/6956/'),
    ('PCBS: Nablus locality mid-year population projections', 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=698'),
    ('Ramallah Public Library', 'https://lolo.ramallah.ps/en/Article/9286/Ramallah-Public-Library'),
    ('PCBS: Ramallah locality mid-year population projections', 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=701'),
    ('Hebron/Al-Khalil Old Town', 'https://whc.unesco.org/en/list/1565/'),
    ('PCBS: Hebron locality mid-year population projections', 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=705'),
    ('Church of the Nativity and the Pilgrimage Route, Bethlehem', 'https://whc.unesco.org/en/list/1433/'),
    ('PCBS: Bethlehem locality mid-year population projections', 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=704'),
    ('Bethlehem Municipality: Organizations', 'https://bethlehem-city.org/en/organizations'),
    ('Ancient Jericho/Tell es-Sultan', 'https://whc.unesco.org/en/list/1687/'),
    ('PCBS: Jericho locality mid-year population projections', 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=702'),
    ('Hisham’s Palace Museum', 'https://www.travelpalestine.ps/en/Article/48/Hisham%27s-Palace-Museum'),
    ('Tradition of Nabulsi soap making in Palestine', 'https://ich.unesco.org/en/RL/tradition-of-nabulsi-soap-making-in-palestine-02112')
)
INSERT INTO source (title, url)
SELECT d.title, d.url FROM data d
WHERE NOT EXISTS (SELECT 1 FROM source s WHERE s.url = d.url);
WITH data (city, city_ar, name) AS (
    VALUES
    ('Nablus', 'نابلس', 'Nābulus'),
    ('Ramallah', 'رام الله', 'Rām Allāh'),
    ('Hebron', 'الخليل', 'Al Khalil'),
    ('Bethlehem', 'بيت لحم', 'Beit Lahm'),
    ('Jericho', 'أريحا', 'Ariha')
)
INSERT INTO village_name (village_id, name, name_type, language)
SELECT v.id, d.name, 'TRANSLITERATION', 'en' FROM data d JOIN village v ON (lower(v.current_name_en) = lower(d.city) OR v.current_name_ar = d.city_ar)
WHERE NOT EXISTS (SELECT 1 FROM village_name n WHERE n.village_id = v.id AND n.name = d.name);
WITH data (city, city_ar) AS (
    VALUES
    ('Nablus', 'نابلس'),
    ('Ramallah', 'رام الله'),
    ('Hebron', 'الخليل'),
    ('Bethlehem', 'بيت لحم'),
    ('Jericho', 'أريحا')
)
INSERT INTO village_locations (village_id, latitude, longitude, governorate, location_description, elevation_m, area_km2, source_provider)
SELECT v.id, v.latitude, v.longitude, v.governorate, v.current_name_ar, v.elevation_m, v.area_km2, 'existing village coordinates'
FROM data d JOIN village v ON (lower(v.current_name_en) = lower(d.city) OR v.current_name_ar = d.city_ar)
WHERE v.latitude IS NOT NULL AND v.longitude IS NOT NULL
ON CONFLICT (village_id) DO NOTHING;
WITH data (city, city_ar, reference_year, population, url) AS (
    VALUES
    ('Nablus', 'نابلس', 2017, 155545, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=698'),
    ('Nablus', 'نابلس', 2020, 164758, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=698'),
    ('Ramallah', 'رام الله', 2017, 38660, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=701'),
    ('Ramallah', 'رام الله', 2020, 41246, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=701'),
    ('Hebron', 'الخليل', 2017, 199319, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=705'),
    ('Hebron', 'الخليل', 2020, 215571, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=705'),
    ('Bethlehem', 'بيت لحم', 2017, 28343, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=704'),
    ('Bethlehem', 'بيت لحم', 2020, 30233, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=704'),
    ('Jericho', 'أريحا', 2017, 20726, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=702'),
    ('Jericho', 'أريحا', 2020, 21891, 'https://microdata.pcbs.gov.ps/statisticsIndicatorsTables.aspx?lang=en&table_id=702')
)
INSERT INTO population_record (village_id, population, reference_year, source_id, notes)
SELECT v.id, d.population, d.reference_year, s.id, 'PCBS mid-year projection for the locality.'
FROM data d JOIN village v ON (lower(v.current_name_en) = lower(d.city) OR v.current_name_ar = d.city_ar) JOIN LATERAL (SELECT min(id) AS id FROM source WHERE url = d.url) s ON s.id IS NOT NULL
WHERE NOT EXISTS (
    SELECT 1 FROM population_record p WHERE p.village_id = v.id AND p.reference_year = d.reference_year
        AND p.source_id = s.id AND p.population = d.population
);
WITH data (city, city_ar, overview, url) AS (
    VALUES
    ('Nablus', 'نابلس', 'نشأت نيابوليس في العهد الروماني قرب موقع تل بلاطة الأثري، وتطورت نابلس لاحقًا كمركز تجاري وصناعي.', 'https://whc.unesco.org/en/tentativelists/6956/'),
    ('Ramallah', 'رام الله', 'تأسست مكتبة رام الله العامة سنة 1957، وكانت أول مرفق ثقافي أنشأته البلدية وفق توثيقها.', 'https://lolo.ramallah.ps/en/Article/9286/Ramallah-Public-Library'),
    ('Hebron', 'الخليل', 'تطورت البلدة القديمة حول الحرم الإبراهيمي، عند تقاطع طرق تجارية تاريخية.', 'https://whc.unesco.org/en/list/1565/'),
    ('Bethlehem', 'بيت لحم', 'تتمحور أهمية بيت لحم التاريخية في التقليد المسيحي حول كنيسة المهد ومسار الحج المرتبط بها.', 'https://whc.unesco.org/en/list/1433/'),
    ('Jericho', 'أريحا', 'يقع تل السلطان إلى الشمال الغربي من أريحا الحالية، ويضم بقايا استيطان قديم قرب عين السلطان.', 'https://whc.unesco.org/en/list/1687/')
)
INSERT INTO village_history (village_id, overview, source_id)
SELECT v.id, d.overview, s.id FROM data d JOIN village v ON (lower(v.current_name_en) = lower(d.city) OR v.current_name_ar = d.city_ar) JOIN LATERAL (SELECT min(id) AS id FROM source WHERE url = d.url) s ON s.id IS NOT NULL
ON CONFLICT (village_id) DO NOTHING;
WITH data (city, city_ar, title, event_year, url) AS (
    VALUES
    ('Nablus', 'نابلس', 'بناء برج الساعة في باب الساحة', 1898, 'https://whc.unesco.org/en/tentativelists/6956/'),
    ('Ramallah', 'رام الله', 'تأسيس مكتبة رام الله العامة', 1957, 'https://lolo.ramallah.ps/en/Article/9286/Ramallah-Public-Library'),
    ('Hebron', 'الخليل', 'إدراج البلدة القديمة في قائمة التراث العالمي', 2017, 'https://whc.unesco.org/en/list/1565/'),
    ('Bethlehem', 'بيت لحم', 'إدراج كنيسة المهد ومسار الحج في قائمة التراث العالمي', 2012, 'https://whc.unesco.org/en/list/1433/'),
    ('Jericho', 'أريحا', 'إدراج أريحا القديمة وتل السلطان في قائمة التراث العالمي', 2023, 'https://whc.unesco.org/en/list/1687/')
)
INSERT INTO village_historical_event (village_id, title, event_year, source_id)
SELECT v.id, d.title, d.event_year, s.id FROM data d JOIN village v ON (lower(v.current_name_en) = lower(d.city) OR v.current_name_ar = d.city_ar) JOIN LATERAL (SELECT min(id) AS id FROM source WHERE url = d.url) s ON s.id IS NOT NULL
WHERE NOT EXISTS (
    SELECT 1 FROM village_historical_event e WHERE e.village_id = v.id AND e.title = d.title AND e.event_year = d.event_year
);
WITH data (city, city_ar, type, name, description, url) AS (
    VALUES
    ('Nablus', 'نابلس', 'CULTURAL_SITE', 'برج الساعة في باب الساحة', 'معلم في قلب البلدة القديمة يوثّق المصدر بناءه سنة 1898.', 'https://whc.unesco.org/en/tentativelists/6956/'),
    ('Ramallah', 'رام الله', 'CULTURAL_SITE', 'مكتبة رام الله العامة', 'معلم ثقافي بلدي يعود تأسيسه إلى سنة 1957.', 'https://lolo.ramallah.ps/en/Article/9286/Ramallah-Public-Library'),
    ('Hebron', 'الخليل', 'CULTURAL_SITE', 'الحرم الإبراهيمي', 'مجمّع معماري وديني في البلدة القديمة بالخليل.', 'https://whc.unesco.org/en/list/1565/'),
    ('Bethlehem', 'بيت لحم', 'CULTURAL_SITE', 'كنيسة المهد', 'كنيسة ضمن موقع التراث العالمي في بيت لحم.', 'https://whc.unesco.org/en/list/1433/'),
    ('Jericho', 'أريحا', 'CULTURAL_SITE', 'تل السلطان', 'موقع أثري يضم طبقات استيطان قرب عين السلطان.', 'https://whc.unesco.org/en/list/1687/')
)
INSERT INTO village_landmark (village_id, type, name, description, source_id)
SELECT v.id, d.type, d.name, d.description, s.id FROM data d JOIN village v ON (lower(v.current_name_en) = lower(d.city) OR v.current_name_ar = d.city_ar) JOIN LATERAL (SELECT min(id) AS id FROM source WHERE url = d.url) s ON s.id IS NOT NULL
WHERE NOT EXISTS (SELECT 1 FROM village_landmark f WHERE f.village_id = v.id AND f.name = d.name AND f.type = d.type);
WITH data (city, city_ar, type, name, description, url) AS (
    VALUES
    ('Nablus', 'نابلس', 'CRAFT', 'صناعة الصابون النابلسي', 'حرفة تقليدية مسجلة لدى اليونسكو سنة 2024.', 'https://ich.unesco.org/en/RL/tradition-of-nabulsi-soap-making-in-palestine-02112'),
    ('Ramallah', 'رام الله', 'CULTURAL_HISTORY', 'تاريخ المكتبة البلدية', 'توثّق البلدية تأسيس المكتبة العامة سنة 1957 بوصفها أول مرافقها الثقافية.', 'https://lolo.ramallah.ps/en/Article/9286/Ramallah-Public-Library'),
    ('Hebron', 'الخليل', 'BUILT_HERITAGE', 'نسيج البلدة القديمة', 'تطور النسيج العمراني التاريخي على التلال وفي الوادي المحيط بالحرم الإبراهيمي.', 'https://whc.unesco.org/en/list/1565/'),
    ('Bethlehem', 'بيت لحم', 'PILGRIMAGE_ROUTE', 'مسار الحج إلى كنيسة المهد', 'مسار تاريخي مرتبط بكنيسة المهد ومدرج معها في موقع التراث العالمي.', 'https://whc.unesco.org/en/list/1433/'),
    ('Jericho', 'أريحا', 'ARCHAEOLOGY', 'الاستيطان القديم قرب عين السلطان', 'يحفظ تل السلطان شواهد انتقال مجتمعات المنطقة إلى الاستقرار في العصر الحجري الحديث.', 'https://whc.unesco.org/en/list/1687/')
)
INSERT INTO village_heritage_item (village_id, type, name, description, source_id)
SELECT v.id, d.type, d.name, d.description, s.id FROM data d JOIN village v ON (lower(v.current_name_en) = lower(d.city) OR v.current_name_ar = d.city_ar) JOIN LATERAL (SELECT min(id) AS id FROM source WHERE url = d.url) s ON s.id IS NOT NULL
WHERE NOT EXISTS (SELECT 1 FROM village_heritage_item f WHERE f.village_id = v.id AND f.name = d.name AND f.type = d.type);
WITH data (city, city_ar, category, name, description, url) AS (
    VALUES
    ('Nablus', 'نابلس', 'ECONOMY', 'صناعة الصابون النابلسي', 'حرفة تاريخية اعتمدت على زيت الزيتون وشكّلت جزءًا من اقتصاد نابلس.', 'https://whc.unesco.org/en/tentativelists/6956/'),
    ('Ramallah', 'رام الله', 'FACILITY', 'مكتبة رام الله العامة', 'مكتبة بلدية تخدم القراء والباحثين.', 'https://lolo.ramallah.ps/en/Article/9286/Ramallah-Public-Library'),
    ('Hebron', 'الخليل', 'ECONOMY', 'التجارة التاريخية', 'تقع البلدة القديمة عند تقاطع طرق سلكتها القوافل التجارية تاريخيًا.', 'https://whc.unesco.org/en/list/1565/'),
    ('Bethlehem', 'بيت لحم', 'FACILITY', 'مركز السلام في بيت لحم', 'مركز ثقافي تذكره بلدية بيت لحم ضمن مؤسسات المدينة.', 'https://bethlehem-city.org/en/organizations'),
    ('Jericho', 'أريحا', 'FACILITY', 'متحف قصر هشام', 'متحف في موقع قصر هشام يعرض مكتشفات من خربة المفجر.', 'https://www.travelpalestine.ps/en/Article/48/Hisham%27s-Palace-Museum')
)
INSERT INTO village_community_item (village_id, category, name, description, source_id)
SELECT v.id, d.category, d.name, d.description, s.id FROM data d JOIN village v ON (lower(v.current_name_en) = lower(d.city) OR v.current_name_ar = d.city_ar) JOIN LATERAL (SELECT min(id) AS id FROM source WHERE url = d.url) s ON s.id IS NOT NULL
WHERE NOT EXISTS (SELECT 1 FROM village_community_item f WHERE f.village_id = v.id AND f.name = d.name AND f.category = d.category);
