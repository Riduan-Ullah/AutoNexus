-- Update course picture URLs to match actual file names in static/course/ directory
-- Note: You may need to adjust these paths based on your actual image file names

UPDATE driving_course SET picture = '/course/beginner_course.jpg' WHERE name = 'Beginner Driving Course';
UPDATE driving_course SET picture = '/course/intermediate_course.jpg' WHERE name = 'Intermediate Driving Course';
UPDATE driving_course SET picture = '/course/advanced_course.jpg' WHERE name = 'Advanced Driving Course';
UPDATE driving_course SET picture = '/course/bike_course.jpg' WHERE name = 'Bike Riding Course';
UPDATE driving_course SET picture = '/course/suv_course.jpg' WHERE name = 'SUV Handling Course';
UPDATE driving_course SET picture = '/course/pro_driver.jpg' WHERE name = 'Professional Driver Course';
