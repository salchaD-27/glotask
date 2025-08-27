// setupF1Tables.cjs
const { Pool } = require('pg');
const dotenv = require('dotenv');
dotenv.config();

const pool = new Pool({
  connectionString: process.env.DATABASE_URL,
});

(async () => {
  try {
    // Show which DB is connected
    const result = await pool.query('SELECT current_database()');
    console.log('Connected to database:', result.rows[0].current_database);

    // Create users table if not exists
    await pool.query(`
      CREATE TABLE IF NOT EXISTS users (
        id SERIAL PRIMARY KEY,
        username VARCHAR(50) UNIQUE NOT NULL,
        email VARCHAR(255) UNIQUE NOT NULL,
        password_hash TEXT,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
      );
    `);
    console.log('Checked/created table: users');

    // Create f1verses metadata table
    await pool.query(`
      CREATE TABLE IF NOT EXISTS f1verses (
        f1id SERIAL PRIMARY KEY,
        owner INTEGER NOT NULL REFERENCES users(id),
        name VARCHAR(255) UNIQUE NOT NULL,
        infinityverse BOOLEAN DEFAULT false NOT NULL,
        lineupcreated BOOLEAN DEFAULT false NOT NULL,
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
      );
    `);
    console.log('Checked/created table: f1verses');

    // Create lineups table (one row per f1id)
    await pool.query(`
      CREATE TABLE IF NOT EXISTS lineups (
        f1id INTEGER PRIMARY KEY REFERENCES f1verses(f1id) ON DELETE CASCADE,
        lineup JSONB NOT NULL,
        infinity_lineup JSONB DEFAULT '[]',
        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
      );
    `);
    console.log('Checked/created table: lineups');

    await pool.end();
    console.log('Database setup completed and connection closed.');
  } catch (error) {
    console.error('Error during DB setup:', error.message);
    await pool.end();
  }
})();
