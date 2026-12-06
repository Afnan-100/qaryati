-- ===================================================================
-- V9: Seed additional Palestinian villages with provenance
-- ===================================================================
-- Adds 3 villages (Al-Auja, Deir Jarir, Kafr Malik) with:
--   - Core village record
--   - Alternative/English name entries (village_name)
--   - Location record (village_locations)
--   - Historical population records (population_record)
--   - Community items (agriculture/economy/facilities)
--   - Landmarks & heritage items
--   - Sources with confidence levels
-- ===================================================================

-- -------------------------------------------------------------------
-- 1) SOURCES
-- -------------------------------------------------------------------
INSERT INTO source (title, url, source_type, author, publication_year, confidence_level, notes)
VALUES
  ('ويكيبيديا العربية - العوجا (قرية فلسطينية)',
   'https://ar.m.wikipedia.org/wiki/العوجا_(قرية_فلسطينية)',
   'ENCYCLOPEDIA', 'ويكيبيديا', 2024, 'MEDIUM',
   'استناداً إلى دليل التجمعات الفلسطيني (أريج)'),

  ('الجهاز المركزي للإحصاء الفلسطيني - التعداد العام 1997',
   'https://www.pcbs.gov.ps/Downloads/book623.pdf',
   'GOVERNMENT', 'PCBS', 1998, 'HIGH',
   'التعداد العام للسكان والمساكن والمنشآت 1997'),

  ('معجم بلدان فلسطين - محمد محمد حسن شراب',
   'https://archive.org/details/SHR1987AR',
   'BOOK', 'محمد محمد حسن شراب', 1987, 'HIGH',
   'معجم تاريخي-جغرافي لبلدان فلسطين');

-- نستخدم CTE لحفظ الـ ids عشان نستخدمها لاحقاً
WITH src AS (
  SELECT id, title FROM source
  WHERE title IN (
    'ويكيبيديا العربية - العوجا (قرية فلسطينية)',
    'الجهاز المركزي للإحصاء الفلسطيني - التعداد العام 1997',
    'معجم بلدان فلسطين - محمد محمد حسن شراب'
  )
)

-- -------------------------------------------------------------------
-- 2) VILLAGES (core records)
-- -------------------------------------------------------------------
INSERT INTO village (
  current_name_ar, current_name_en, name_origin,
  municipality, governorate,
  latitude, longitude, elevation_m, area_km2,
  status, created_by, updated_by
)
VALUES
  -- العوجا: بيانات مكتملة نسبياً
  ('العوجا', 'Al-Auja', NULL,
   'بلدية أريحا', 'محافظة أريحا والأغوار',
   31.9476000, 35.4618000, -230, 10.79,
   'PUBLISHED', 'seed', 'seed'),

  -- دير جرير: بدون إحداثيات، بيانات جزئية
  ('دير جرير', 'Deir Jarir', NULL,
   NULL, 'محافظة رام الله والبيرة',
   NULL, NULL, 900, 33.162,
   'PUBLISHED', 'seed', 'seed'),

  -- كفر مالك: بدون إحداثيات، بيانات جزئية
  ('كفر مالك', 'Kafr Malik', NULL,
   NULL, 'محافظة رام الله والبيرة',
   NULL, NULL, 819, 58.000,
   'PUBLISHED', 'seed', 'seed');

-- -------------------------------------------------------------------
-- 3) VILLAGE NAMES (English name entry per village)
-- -------------------------------------------------------------------
INSERT INTO village_name (village_id, name, name_type, language, notes)
SELECT id, current_name_en, 'TRANSLITERATION', 'en', 'الاسم الإنجليزي المعتمد'
FROM village
WHERE current_name_en IN ('Al-Auja', 'Deir Jarir', 'Kafr Malik');

-- -------------------------------------------------------------------
-- 4) VILLAGE LOCATIONS (only where we have coordinates)
-- -------------------------------------------------------------------
INSERT INTO village_locations (
  village_id, latitude, longitude, governorate,
  location_description, nearby_places, elevation_m, area_km2, source_provider
)
SELECT
  v.id, 31.9476000, 35.4618000, 'محافظة أريحا والأغوار',
  'تقع على بعد 12 كم شمال شرق مدينة أريحا، على الطريق الإقليمي الشرقي بمحاذاة نهر الأردن',
  'أريحا، مخيم عقبة جبر، نهر الأردن',
  -230, 10.79, 'Wikipedia/Areej'
FROM village v
WHERE v.current_name_en = 'Al-Auja';

INSERT INTO village_locations (
  village_id, latitude, longitude, governorate,
  location_description, nearby_places, elevation_m, area_km2, source_provider
)
SELECT
  v.id, 31.9700000, 35.3100000, 'محافظة رام الله والبيرة',
  'تقع شمال شرق رام الله',
  'كفر مالك، الطينة، سلود، رام الله',
  900, 33.162, 'PCBS/Areej'
FROM village v
WHERE v.current_name_en = 'Deir Jarir';

-- كفر مالك: الإحداثيات غير متوفرة في المصدر، نضع تقديرية من أريج
INSERT INTO village_locations (
  village_id, latitude, longitude, governorate,
  location_description, nearby_places, elevation_m, area_km2, source_provider
)
SELECT
  v.id, 31.9700000, 35.3400000, 'محافظة رام الله والبيرة',
  'تقع شمال شرق مدينة رام الله',
  'دير جرير، الطينة، ترمسعيا، رام الله',
  819, 58.000, 'Areej/Shrab'
FROM village v
WHERE v.current_name_en = 'Kafr Malik';

-- -------------------------------------------------------------------
-- 5) POPULATION RECORDS
-- reference_year NOT NULL => نستخدم سنة المرجع/النشر، ونوضح بالـ notes
-- -------------------------------------------------------------------
INSERT INTO population_record (
  village_id, population, reference_year, source_id, notes, verified, created_by
)
SELECT v.id, 4132, 2024,
  (SELECT id FROM source WHERE title = 'ويكيبيديا العربية - العوجا (قرية فلسطينية)'),
  'السنة الدقيقة غير مذكورة في المصدر؛ 2024 هي سنة النشر. البيانات منسوبة إلى دليل التجمعات (أريج).',
  FALSE, 'seed'
FROM village v WHERE v.current_name_en = 'Al-Auja';

INSERT INTO population_record (
  village_id, population, reference_year, source_id, notes, verified, created_by
)
SELECT v.id, 3044, 1997,
  (SELECT id FROM source WHERE title = 'الجهاز المركزي للإحصاء الفلسطيني - التعداد العام 1997'),
  'تعداد 1997 الرسمي.',
  TRUE, 'seed'
FROM village v WHERE v.current_name_en = 'Deir Jarir';

INSERT INTO population_record (
  village_id, population, reference_year, source_id, notes, verified, created_by
)
SELECT v.id, 1755, 1951,
  (SELECT id FROM source WHERE title = 'معجم بلدان فلسطين - محمد محمد حسن شراب'),
  'إحصاء من معجم شراب؛ سنة المرجع 1951.',
  FALSE, 'seed'
FROM village v WHERE v.current_name_en = 'Kafr Malik';

-- -------------------------------------------------------------------
-- 6) COMMUNITY ITEMS (agriculture / economy / facility)
-- category CHECK: 'AGRICULTURE','ECONOMY','FACILITY'
-- -------------------------------------------------------------------
INSERT INTO village_community_item (village_id, category, name, description, source_id)
SELECT v.id, 'AGRICULTURE', 'الزيتون',
  'زراعة الزيتون على مساحة 7840 دونم؛ من أهم المحاصيل في القرية.',
  (SELECT id FROM source WHERE title = 'معجم بلدان فلسطين - محمد محمد حسن شراب')
FROM village v WHERE v.current_name_en = 'Kafr Malik';

INSERT INTO village_community_item (village_id, category, name, description, source_id)
SELECT v.id, 'AGRICULTURE', 'العنب والتين واللوز',
  'محاصيل فاكهية تقليدية في القرية.',
  (SELECT id FROM source WHERE title = 'معجم بلدان فلسطين - محمد محمد حسن شراب')
FROM village v WHERE v.current_name_en = 'Kafr Malik';

INSERT INTO village_community_item (village_id, category, name, description, source_id)
SELECT v.id, 'FACILITY', 'عين سامية',
  'أقوى نبع مائي في منطقة رام الله، يقع في القرية.',
  (SELECT id FROM source WHERE title = 'معجم بلدان فلسطين - محمد محمد حسن شراب')
FROM village v WHERE v.current_name_en = 'Kafr Malik';

INSERT INTO village_community_item (village_id, category, name, description, source_id)
SELECT v.id, 'AGRICULTURE', 'الزراعة (عام)',
  'زراعة الزيتون والخضروات؛ القرية تعتمد اقتصادياً على الزراعة.',
  (SELECT id FROM source WHERE title = 'الجهاز المركزي للإحصاء الفلسطيني - التعداد العام 1997')
FROM village v WHERE v.current_name_en = 'Deir Jarir';

-- -------------------------------------------------------------------
-- 7) LANDMARKS
-- -------------------------------------------------------------------
INSERT INTO village_landmark (village_id, name, type, description, source_id)
SELECT v.id, 'ضريح الشيخ أحمد', 'RELIGIOUS_SITE',
  'يقع داخل أحد مساجد القرية.',
  (SELECT id FROM source WHERE title = 'معجم بلدان فلسطين - محمد محمد حسن شراب')
FROM village v WHERE v.current_name_en = 'Kafr Malik';

INSERT INTO village_landmark (village_id, name, type, description, source_id)
SELECT v.id, 'مقام الشيخ زيد', 'RELIGIOUS_SITE',
  'يقع جنوب القرية، يحترمه أهل القرية.',
  (SELECT id FROM source WHERE title = 'معجم بلدان فلسطين - محمد محمد حسن شراب')
FROM village v WHERE v.current_name_en = 'Kafr Malik';

-- -------------------------------------------------------------------
-- 8) HERITAGE ITEMS
-- -------------------------------------------------------------------
INSERT INTO village_heritage_item (village_id, name, type, description, source_id)
SELECT v.id, 'الزراعة التقليدية (الزيتون)', 'AGRICULTURAL_PRACTICE',
  'زراعة الزيتون جزء من التراث الاقتصادي والثقافي للقرية.',
  (SELECT id FROM source WHERE title = 'معجم بلدان فلسطين - محمد محمد حسن شراب')
FROM village v WHERE v.current_name_en = 'Kafr Malik';

-- -------------------------------------------------------------------
-- 9) VILLAGE HISTORY (one row per village)
-- village_history.village_id PRIMARY KEY
-- -------------------------------------------------------------------
INSERT INTO village_history (village_id, overview, source_id)
SELECT v.id,
  'قرية فلسطينية في محافظة أريحا والأغوار، تقع على بعد 12 كم شمال شرق أريحا. '
  'تشتهر بزراعة الموز والحمضيات بفضل قربها من نهر الأردن.',
  (SELECT id FROM source WHERE title = 'ويكيبيديا العربية - العوجا (قرية فلسطينية)')
FROM village v WHERE v.current_name_en = 'Al-Auja';

INSERT INTO village_history (village_id, overview, source_id)
SELECT v.id,
  'قرية فلسطينية في محافظة رام الله والبيرة، تقع شمال شرق رام الله. '
  'تشتهر بزراعة الزيتون، وتبلغ مساحتها الإجمالية 33162 دونم.',
  (SELECT id FROM source WHERE title = 'الجهاز المركزي للإحصاء الفلسطيني - التعداد العام 1997')
FROM village v WHERE v.current_name_en = 'Deir Jarir';

INSERT INTO village_history (village_id, overview, source_id)
SELECT v.id,
  'قرية فلسطينية قديمة في محافظة رام الله والبيرة. '
  'فيها عين سامية، وهي من أهم مواقع محافظة رام الله. تحتوي على مقامات دينية.'
  ,
  (SELECT id FROM source WHERE title = 'معجم بلدان فلسطين - محمد محمد حسن شراب')
FROM village v WHERE v.current_name_en = 'Kafr Malik';