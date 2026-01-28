-- Update car image URLs to match actual file names in static/car/ directory
-- Files use underscores instead of hyphens

UPDATE car SET image_url = '/car/audi_q7.jpg' WHERE name = 'Audi Q7';
UPDATE car SET image_url = '/car/bmw_x5.jpg' WHERE name = 'BMW X5';
UPDATE car SET image_url = '/car/porsche_911.jpg' WHERE name = 'Porsche 911';
UPDATE car SET image_url = '/car/toyota_camry.jpg' WHERE name = 'Toyota Camry';
UPDATE car SET image_url = '/car/Jeep_Wrangler.jpg' WHERE name = 'Jeep Wrangler';  -- Note: capital J
UPDATE car SET image_url = '/car/tesla_3.jpg' WHERE name = 'Tesla Model 3';  -- Note: file is tesla_3.jpg, not tesla-model-3.jpg
