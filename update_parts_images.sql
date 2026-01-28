-- Update parts image URLs to use /part/ instead of resources/part/
-- This matches the static resource handler configuration

UPDATE parts SET image_url = '/part/brake_pad.jpg' WHERE sku = 'SKU001';
UPDATE parts SET image_url = '/part/car_battery.jpg' WHERE sku = 'SKU002';
UPDATE parts SET image_url = '/part/air_filter.jpg' WHERE sku = 'SKU003';
UPDATE parts SET image_url = '/part/engine_oil.jpg' WHERE sku = 'SKU004';
UPDATE parts SET image_url = '/part/headlight_bulb.jpg' WHERE sku = 'SKU005';
UPDATE parts SET image_url = '/part/radiator.jpg' WHERE sku = 'SKU006';
UPDATE parts SET image_url = '/part/spark_plug.jpg' WHERE sku = 'SKU007';
UPDATE parts SET image_url = '/part/clutch_plate.jpg' WHERE sku = 'SKU008';
UPDATE parts SET image_url = '/part/shock_absorber.jpg' WHERE sku = 'SKU009';
