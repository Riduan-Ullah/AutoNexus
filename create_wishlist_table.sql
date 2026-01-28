-- Create wishlist table
CREATE TABLE IF NOT EXISTS wishlist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_type ENUM('car', 'service', 'driving_course', 'part') NOT NULL,
    item_id INT NOT NULL,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Indexes for performance
    INDEX idx_user_id (user_id),
    INDEX idx_item_type (item_type),
    INDEX idx_item_id (item_id),
    
    -- Constraints
    FOREIGN KEY (user_id) REFERENCES customers(user_id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_item (user_id, item_type, item_id)
);

-- Verify table was created
DESCRIBE wishlist;
