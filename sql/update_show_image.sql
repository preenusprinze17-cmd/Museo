-- update_show_image.sql : adds an image link to every show. Run ONCE.
USE museo;
ALTER TABLE shows ADD COLUMN image_url VARCHAR(500) NULL AFTER description;
