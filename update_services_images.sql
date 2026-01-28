-- Update service picture URLs to match actual file names in static/service/ directory
-- Note: You may need to adjust these paths based on your actual image file names

-- Customization services
UPDATE services SET picture = '/service/customization/alloy_wheels.jpg' WHERE name = 'Alloy Wheels Upgrade';
UPDATE services SET picture = '/service/customization/custom_paint.jpg' WHERE name = 'Custom Paint';
UPDATE services SET picture = '/service/customization/leather_seats.jpg' WHERE name = 'Leather Seat Covers';
UPDATE services SET picture = '/service/customization/led_headlights.jpg' WHERE name = 'LED Headlights';
UPDATE services SET picture = '/service/customization/exhaust_upgrade.jpg' WHERE name = 'Exhaust Upgrade';
UPDATE services SET picture = '/service/customization/sound_system.jpg' WHERE name = 'Sound System Upgrade';

-- Maintenance services
UPDATE services SET picture = '/service/maintenance/oil_change.jpg' WHERE name = 'Oil Change';
UPDATE services SET picture = '/service/maintenance/brake_service.jpg' WHERE name = 'Brake Service';
UPDATE services SET picture = '/service/maintenance/engine_tuneup.jpg' WHERE name = 'Engine Tune-Up';
UPDATE services SET picture = '/service/maintenance/chain_lubrication.jpg' WHERE name = 'Chain Lubrication';
UPDATE services SET picture = '/service/maintenance/battery_check.jpg' WHERE name = 'Battery Check';
UPDATE services SET picture = '/service/maintenance/tire_rotation.jpg' WHERE name = 'Tire Rotation';

-- Car wash services
UPDATE services SET picture = '/service/car_wash/basic_wash.jpg' WHERE name = 'Basic Wash';
UPDATE services SET picture = '/service/car_wash/deluxe_wash.jpg' WHERE name = 'Deluxe Wash';
UPDATE services SET picture = '/service/car_wash/premium_wash.jpg' WHERE name = 'Premium Wash';
UPDATE services SET picture = '/service/car_wash/suv_wash.jpg' WHERE name = 'SUV Deep Clean';
UPDATE services SET picture = '/service/car_wash/bike_wash.jpg' WHERE name = 'Bike Shine';
UPDATE services SET picture = '/service/car_wash/luxury_wash.jpg' WHERE name = 'Luxury Detailing';
