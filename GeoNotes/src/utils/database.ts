import * as SQLite from 'expo-sqlite';
import { GeoNote } from '../types';

let db: SQLite.SQLiteDatabase | null = null;

// Открываем соединение с БД (один раз)
async function getDb(): Promise<SQLite.SQLiteDatabase> {
  if (!db) {
    db = await SQLite.openDatabaseAsync('geonotes.db');
  }
  return db;
}

// Инициализация таблицы
export async function initDatabase(): Promise<void> {
  const database = await getDb();
  await database.execAsync(`
    CREATE TABLE IF NOT EXISTS notes (
      id TEXT PRIMARY KEY NOT NULL,
      title TEXT NOT NULL,
      content TEXT NOT NULL,
      latitude REAL NOT NULL,
      longitude REAL NOT NULL,
      address TEXT,
      photoUri TEXT,
      createdAt INTEGER NOT NULL
    );
  `);
  console.log('Database initialized');
}

// Получение всех заметок
export async function getNotes(): Promise<GeoNote[]> {
  const database = await getDb();
  // getAllAsync автоматически преобразует строки в объекты типа GeoNote
  const result = await database.getAllAsync<GeoNote>(
    'SELECT * FROM notes ORDER BY createdAt DESC'
  );
  return result;
}

// Добавление заметки
export async function addNote(note: GeoNote): Promise<void> {
  const database = await getDb();
  await database.runAsync(
    `INSERT INTO notes (id, title, content, latitude, longitude, address, photoUri, createdAt)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
    [
      note.id,
      note.title,
      note.content,
      note.latitude,
      note.longitude,
      note.address ?? null,   // undefined → null
      note.photoUri ?? null,  // undefined → null
      note.createdAt
    ]
  );
}

// Удаление заметки
export async function deleteNote(id: string): Promise<void> {
  const database = await getDb();
  await database.runAsync('DELETE FROM notes WHERE id = ?', [id]);
}

// Обновление заметки
export async function updateNote(note: GeoNote): Promise<void> {
  const database = await getDb();
  await database.runAsync(
    `UPDATE notes SET title = ?, content = ?, latitude = ?, longitude = ?, address = ?, photoUri = ?, createdAt = ?
     WHERE id = ?`,
    [
      note.title,
      note.content,
      note.latitude,
      note.longitude,
      note.address ?? null,
      note.photoUri ?? null,
      note.createdAt,
      note.id
    ]
  );
}