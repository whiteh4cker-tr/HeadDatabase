CREATE TABLE head (
  id INT PRIMARY KEY,
  source VARCHAR(8) NOT NULL,
  category VARCHAR(32) NOT NULL,
  name VARCHAR(255) NOT NULL,
  uuid VARCHAR(36) NOT NULL UNIQUE,
  "value" VARCHAR(1024),
  player_name VARCHAR(16),
  tags VARCHAR(2048)
);
CREATE TABLE meta ("key" VARCHAR(64) PRIMARY KEY, "value" VARCHAR(255));
INSERT INTO head VALUES (1, 'custom', 'blocks', 'Apple', 'uuid-1', 'eyJh', NULL, 'Fruit,Food');
INSERT INTO head VALUES (2, 'custom', 'blocks', 'Apple Pie', 'uuid-2', 'eyJi', NULL, 'Food,Dessert');
INSERT INTO head VALUES (3, 'custom', 'plants', 'Apple Tree', 'uuid-3', 'eyJj', NULL, 'Tree,Nature');
INSERT INTO head VALUES (4, 'custom', 'animals', 'Cow', 'uuid-4', 'eyJk', NULL, 'Animal,Mammal');
INSERT INTO head VALUES (5, 'player', 'humans', 'Steve', 'uuid-5', 'eyJl', 'Steve', 'Male');
INSERT INTO head VALUES (6, 'custom', 'blocks', 'Dirt', 'uuid-6', 'eyJm', NULL, 'Vanilla,Block');
